# Universal Dynamic Island

Portable Android Dynamic Island project inspired by PenguinOS. Independent from Nex Tuner and Fox Tuner.

## Source bundle

The current local working source package is Alpha 5. It adds runtime Poco F6 cutout geometry support and a verified device research profile. The repository's original Alpha 3 archive remains available; the Alpha 5 source package is attached in the development conversation pending a full expanded-source import.

## Build

Requirements: JDK 17, Android SDK platform 35, Android build tools 35.0.0 and Gradle 8.9+.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
```

## Poco F6 device profile

See [docs/DEVICE_PROFILE_PERIDOT.md](docs/DEVICE_PROFILE_PERIDOT.md). The portable runtime reads cutout bounds from Android WindowInsets instead of hard-coding ROM overlay dimensions.

## Important limitations

This is an alpha source project, not a verified device-ready APK. Native status-bar icon overlap, lockscreen/doze, shade and Recents parity need ROM-specific SystemUI adapters. No APK has been compiled or tested on physical hardware in this environment.
