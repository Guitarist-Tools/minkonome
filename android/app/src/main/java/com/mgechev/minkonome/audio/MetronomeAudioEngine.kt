package com.mgechev.minkonome.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.os.Process
import com.mgechev.minkonome.model.AccentLevel
import com.mgechev.minkonome.model.AccentStyleConfig
import com.mgechev.minkonome.model.SoundVoice
import com.mgechev.minkonome.model.Subdivision
import com.mgechev.minkonome.model.TimeSignature
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Immutable runtime configuration consumed lock-free by the audio render thread.
 */
data class MetronomePlaybackConfig(
    val bpm: Int = MetronomeScheduler.DEFAULT_BPM,
    val beatsPerBar: Int = 4,
    val subdivision: Subdivision = Subdivision.QUARTER,
    val accents: List<AccentLevel> = TimeSignature(4, 4).defaultAccents(),
    val styleConfig: AccentStyleConfig = AccentStyleConfig(),
)

private class RenderedKit(
    val config: MetronomePlaybackConfig,
    val strong: FloatArray,
    val regular: FloatArray,
    val soft: FloatArray,
    val chime: FloatArray,
)

private class ActiveVoice(
    val buffer: FloatArray,
    var cursor: Int = 0,
)

/**
 * Sample-accurate low-latency Android AudioTrack metronome engine running on a real-time audio thread.
 */
class MetronomeAudioEngine(
    private val sampleRate: Int = ClickSoundSynthesizer.DEFAULT_SAMPLE_RATE,
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val isTicking = AtomicBoolean(false)
    private val shouldResetCursor = AtomicBoolean(false)
    private val isThreadRunning = AtomicBoolean(false)
    private val oneShotQueue = ConcurrentLinkedQueue<FloatArray>()
    private val stepListener = AtomicReference<((ScheduledStep) -> Unit)?>(null)
    private val kitRef = AtomicReference(buildKit(MetronomePlaybackConfig()))

    private var audioThread: Thread? = null

    fun setStepHandler(handler: ((ScheduledStep) -> Unit)?) {
        stepListener.set(handler)
    }

    fun applyConfig(config: MetronomePlaybackConfig) {
        kitRef.set(buildKit(config))
    }

    fun start() {
        ensureAudioThreadStarted()
        shouldResetCursor.set(true)
        isTicking.set(true)
    }

    fun stop() {
        isTicking.set(false)
    }

    fun audition(voice: SoundVoice, level: AccentLevel, volume: Float) {
        ensureAudioThreadStarted()
        val samples = ClickSoundSynthesizer.renderClick(voice, level, volume, sampleRate)
        if (samples.isNotEmpty()) {
            oneShotQueue.offer(samples)
        }
    }

    fun playCompletionChime() {
        ensureAudioThreadStarted()
        val chime = kitRef.get().chime
        if (chime.isNotEmpty()) {
            oneShotQueue.offer(chime)
        }
    }

    fun release() {
        isTicking.set(false)
        isThreadRunning.set(false)
        audioThread?.interrupt()
        audioThread = null
    }

    private fun ensureAudioThreadStarted() {
        if (!isThreadRunning.compareAndSet(false, true)) return
        val thread = Thread(::runAudioLoop, "MinkonomeAudioThread")
        audioThread = thread
        thread.start()
    }

    private fun runAudioLoop() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
        val track = createAudioTrack() ?: run {
            isThreadRunning.set(false)
            return
        }

        val blockSize = 256
        val output = FloatArray(blockSize)
        val activeVoices = ArrayList<ActiveVoice>(8)
        var position = StepPosition(0, 0, 0)
        var samplesUntilNextStep = 0.0

        try {
            track.play()
            while (isThreadRunning.get()) {
                val kit = kitRef.get()
                if (shouldResetCursor.compareAndSet(true, false)) {
                    position = StepPosition(0, 0, 0)
                    samplesUntilNextStep = 0.0
                    activeVoices.clear()
                }
                drainOneShots(activeVoices)

                val ticking = isTicking.get()
                if (!ticking && activeVoices.isEmpty()) {
                    output.fill(0f)
                    track.write(output, 0, blockSize, AudioTrack.WRITE_BLOCKING)
                    continue
                }

                val stepLength = MetronomeScheduler.samplesPerStep(
                    bpm = kit.config.bpm,
                    subdivision = kit.config.subdivision,
                    sampleRate = sampleRate.toDouble(),
                )
                if (position.beatIndex >= kit.config.beatsPerBar) {
                    position = StepPosition(position.barIndex, 0, 0)
                }

                for (frame in 0 until blockSize) {
                    if (ticking) {
                        if (samplesUntilNextStep <= 0.0) {
                            position = triggerStep(position, kit, activeVoices)
                            samplesUntilNextStep += stepLength
                        }
                        samplesUntilNextStep -= 1.0
                    }
                    output[frame] = mixActiveVoices(activeVoices)
                }

                track.write(output, 0, blockSize, AudioTrack.WRITE_BLOCKING)
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
            isThreadRunning.set(false)
        }
    }

    private fun triggerStep(
        position: StepPosition,
        kit: RenderedKit,
        activeVoices: MutableList<ActiveVoice>,
    ): StepPosition {
        val level = MetronomeScheduler.accentLevel(
            beatIndex = position.beatIndex,
            subStepIndex = position.subStepIndex,
            accents = kit.config.accents,
            subdivision = kit.config.subdivision,
        )
        val step = ScheduledStep(position.barIndex, position.beatIndex, position.subStepIndex, level)
        val buffer = when (level) {
            AccentLevel.STRONG -> kit.strong
            AccentLevel.REGULAR -> kit.regular
            AccentLevel.SOFT -> kit.soft
            AccentLevel.MUTED -> FloatArray(0)
        }
        if (buffer.isNotEmpty()) {
            enqueueVoice(buffer, activeVoices)
        }
        stepListener.get()?.let { callback ->
            mainHandler.post { callback(step) }
        }
        return MetronomeScheduler.nextPosition(
            barIndex = position.barIndex,
            beatIndex = position.beatIndex,
            subStepIndex = position.subStepIndex,
            beatsPerBar = kit.config.beatsPerBar,
            subdivision = kit.config.subdivision,
        )
    }

    private fun drainOneShots(activeVoices: MutableList<ActiveVoice>) {
        while (true) {
            val next = oneShotQueue.poll() ?: break
            enqueueVoice(next, activeVoices)
        }
    }

    private fun enqueueVoice(buffer: FloatArray, activeVoices: MutableList<ActiveVoice>) {
        if (activeVoices.size >= 6) {
            activeVoices.removeAt(0)
        }
        activeVoices.add(ActiveVoice(buffer))
    }

    private fun mixActiveVoices(activeVoices: MutableList<ActiveVoice>): Float {
        if (activeVoices.isEmpty()) return 0f
        var sum = 0f
        var index = activeVoices.lastIndex
        while (index >= 0) {
            val voice = activeVoices[index]
            if (voice.cursor < voice.buffer.size) {
                sum += voice.buffer[voice.cursor]
                voice.cursor += 1
            } else {
                activeVoices.removeAt(index)
            }
            index -= 1
        }
        return sum.coerceIn(-0.98f, 0.98f)
    }

    private fun createAudioTrack(): AudioTrack? {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_FLOAT,
        )
        if (minBuf <= 0) return null
        val bufferBytes = maxOf(minBuf, 2048)
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .build()
    }

    private fun buildKit(config: MetronomePlaybackConfig): RenderedKit = RenderedKit(
        config = config,
        strong = ClickSoundSynthesizer.renderClick(
            config.styleConfig.strong.voice,
            AccentLevel.STRONG,
            config.styleConfig.strong.volume,
            sampleRate,
        ),
        regular = ClickSoundSynthesizer.renderClick(
            config.styleConfig.regular.voice,
            AccentLevel.REGULAR,
            config.styleConfig.regular.volume,
            sampleRate,
        ),
        soft = ClickSoundSynthesizer.renderClick(
            config.styleConfig.soft.voice,
            AccentLevel.SOFT,
            config.styleConfig.soft.volume,
            sampleRate,
        ),
        chime = ClickSoundSynthesizer.renderCompletionChime(sampleRate),
    )
}
