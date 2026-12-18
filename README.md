# Hall of Fame: Native Android starter project

This is the first native Android source package for Hall of Fame. It is intended for Android 8.0 (API 26) and newer, including the Galaxy A16. The app targets Android 15 (API 35) at this stage. It is not yet a final release APK.

## Included in this source package

- Kotlin Android application structure.
- Media3 ExoPlayer + MediaSessionService for playback architecture.
- MediaStore audio permission and local music-library scan.
- Basic native player screen with track selection, play, pause and next.
- Room playlist entities and DAO foundation.
- Sound-engine parameter contract with the agreed frequency targets.
- GitHub Actions workflow to build a debug APK.

## Important status

This package is a native alpha foundation, not the finished Hall of Fame player. The following still need implementation and device testing before a release:
- Full custom DSP: M/S wide stereo, stereo concert-hall reverb/impulse response, EQ filters and safe output limiting.
- Complete playlist screens and playlist editing/reordering UI.
- Crossfade engine and duration control.
- Routine scheduler and sleep/play timer UI.
- Saved sound profiles, favourites, queue management, album art and folder browser.
- Proper error handling, lifecycle testing, battery behavior, accessibility and release signing.

The sound settings data class records the agreed design targets; it does not apply the effects yet. No claim is made that the effects are active in this alpha.

## Build

Open this folder in Android Studio. Use JDK 17 and Android SDK 35. Allow Gradle to sync, then run:

```bash
gradle :app:assembleDebug
```

The debug APK will be at:

`app/build/outputs/apk/debug/app-debug.apk`

For GitHub Actions, upload this folder to the repository and run the **Android debug build** workflow. Download the generated workflow artifact to obtain the debug APK.

## Upload to the existing repository

Upload the contents of this ZIP into the repository root, preserving folder structure. Do not upload the outer ZIP as the only repository file. Keep the old prototype ZIP archived separately until the native project is confirmed.

Repository: https://github.com/number9ines9-lab/Hallo-of-fame-

## Compatibility and permissions

- Minimum Android version: Android 8.0 (API 26).
- Target SDK: 35.
- The app requests access to audio files to display the local music library.
- Android may require notification permission for visible playback notifications.
- Exact-time routines and reliable scheduled playback are not implemented in this alpha.
