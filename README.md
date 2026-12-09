# VYBE Android

A native Android local-music-player starter project with a luxury dark/gold interface and Media3 background playback.

## Build an installable APK

1. Install Android Studio on a computer.
2. Open this `VYBE-Android` folder in Android Studio.
3. Allow Gradle to sync and install the Android SDK Platform 35 if prompted.
4. Connect your Android phone with USB debugging enabled, or use the emulator.
5. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
6. Android Studio creates the APK under `app/build/outputs/apk/debug/app-debug.apk`.
7. Transfer that APK to your phone and open it to install. You may need to allow installation from that source.

## Features in this starter

- Reads audio tracks indexed by Android MediaStore after you grant audio permission.
- Plays local audio through AndroidX Media3 ExoPlayer.
- Playback is hosted in a MediaSessionService for background playback and system media controls.
- Previous, play/pause, next, and rescan controls.

## Notes

This is an Android Studio source project, not a precompiled APK. It needs to be built with Android Studio/Gradle before installation. The initial starter focuses on reliable local playback; artwork display, playlists/favourites persistence, richer search, and polished notification artwork are planned enhancements. No music is uploaded anywhere.
