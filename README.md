<p align="center">
  <img src="Minkonome/Resources/Assets.xcassets/AppIcon.appiconset/AppIcon-1024.png" width="112" alt="Minkonome App Icon" />
</p>

<h1 align="center">Minkonome</h1>

<p align="center">
  Minimalist, sample-accurate native iOS (SwiftUI) and Android (Kotlin / Jetpack Compose) metronome built in the <strong>Guitarist Tools</strong> family.
</p>

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/main-dark.png" width="210" alt="Main Metronome - Dark Mode" /><br /><sub><strong>Main (Dark)</strong></sub></td>
    <td align="center"><img src="docs/screenshots/main-light.png" width="210" alt="Main Metronome - Light Mode" /><br /><sub><strong>Main (Light)</strong></sub></td>
    <td align="center"><img src="docs/screenshots/presets.png" width="210" alt="Quick-Start Presets Drawer" /><br /><sub><strong>Presets</strong></sub></td>
    <td align="center"><img src="docs/screenshots/focus.png" width="210" alt="Immersive Focus Mode" /><br /><sub><strong>Focus Mode</strong></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/rhythm.png" width="210" alt="Time Signatures and Subdivisions" /><br /><sub><strong>Rhythm &amp; Subdivisions</strong></sub></td>
    <td align="center"><img src="docs/screenshots/practice.png" width="210" alt="Practice Timer" /><br /><sub><strong>Practice Timer</strong></sub></td>
    <td align="center"><img src="docs/screenshots/accents.png" width="210" alt="Custom Accents and Sounds" /><br /><sub><strong>Accents &amp; Sounds</strong></sub></td>
    <td></td>
  </tr>
</table>

## Features (iOS & Android)

- **Precision Tempo Control**: Giant tabular BPM readout (20-300 BPM), horizontal swipe-to-scrub wheel with haptic ticks, repeatable `-`/`+` steppers, and Tap Tempo.
- **Time Signatures & Subdivisions**: Support for meters from 1/2 to 16/16 with quick presets (2/4, 3/4, 4/4, 5/4, 6/8, 7/8, 12/8) and 8 rhythmic subdivisions (quarter, eighth, triplet, sixteenth, off-beat eighth, and triplet syncopations).
- **Custom Accents & Synthesized Sound Engine**: Per-beat 4-state accent capsules (`muted`, `soft`, `regular`, `strong`), 5 customizable accent colors, per-tier volume sliders, and 16 synthesized click voices across Classic, Digital, Drum, and Wood families powered by `AVAudioSourceNode` (iOS) and low-latency `AudioTrack` (Android).
- **Immersive Focus Mode**: Distraction-free view featuring a beat-synced luminous pendulum pulse, slim beat indicators, and wake lock.
- **Practice Timer & Stats**: Limit sessions by time (`By Time`) or measures (`By Bars`) with `No Limit`, `Single Run`, and `Practice Timer` modes, plus automatic Today and 7-day Weekly streak tracking.
- **Quick-Start Presets**: Slide-up Presets drawer with starter templates and custom preset saving.
- **Home Screen Widgets & Background Playback**:
  - iOS: WidgetKit Home/Lock Screen widgets + Dynamic Island Live Activity + background audio session.
  - Android: AppWidget Home Screen widgets (Quick Practice, Weekly Practice, Quick Presets) + foreground `mediaPlayback` service notification.
- **Light & Dark Modes**: Adaptive minimalist palettes with System, Dark, and Light overrides.

## iOS

```bash
xcodegen generate
open Minkonome.xcodeproj
```

## Android

```bash
cd android
./gradlew :app:testDebugUnitTest :app:assembleDebug
```
