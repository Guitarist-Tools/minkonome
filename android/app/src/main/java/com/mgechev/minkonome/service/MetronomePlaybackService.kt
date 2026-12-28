package com.mgechev.minkonome.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.mgechev.minkonome.MainActivity
import com.mgechev.minkonome.R

/**
 * Foreground mediaPlayback service keeping the metronome alive when backgrounded or screen-locked.
 */
class MetronomePlaybackService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopCallback?.invoke()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_UPDATE, ACTION_START -> {
                val bpm = intent.getIntExtra(EXTRA_BPM, 120)
                val meter = intent.getStringExtra(EXTRA_METER) ?: "4 / 4"
                val clock = intent.getStringExtra(EXTRA_CLOCK) ?: "00:00"
                val notification = buildNotification(bpm, meter, clock)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun buildNotification(bpm: Int, meter: String, clock: String): Notification {
        ensureChannel()
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, MetronomePlaybackService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_brand_mark)
            .setContentTitle("Minkonome · $bpm BPM")
            .setContentText("$meter · $clock")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openIntent)
            .addAction(0, "Stop", stopIntent)
            .build()
    }

    private fun ensureChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Metronome Playback",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Shows live tempo while Minkonome is ticking in the background."
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "minkonome_playback"
        private const val NOTIFICATION_ID = 4201
        private const val ACTION_START = "com.mgechev.minkonome.action.START"
        private const val ACTION_UPDATE = "com.mgechev.minkonome.action.UPDATE"
        private const val ACTION_STOP = "com.mgechev.minkonome.action.STOP"
        private const val EXTRA_BPM = "extra_bpm"
        private const val EXTRA_METER = "extra_meter"
        private const val EXTRA_CLOCK = "extra_clock"

        @Volatile
        var stopCallback: (() -> Unit)? = null

        fun startOrUpdate(context: Context, bpm: Int, meter: String, clock: String) {
            val intent = Intent(context, MetronomePlaybackService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_BPM, bpm)
                putExtra(EXTRA_METER, meter)
                putExtra(EXTRA_CLOCK, clock)
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, MetronomePlaybackService::class.java))
            }
        }
    }
}
