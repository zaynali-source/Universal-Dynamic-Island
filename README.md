# Universal Dynamic Island

Portable Android Dynamic Island project inspired by PenguinOS. Independent from Nex Tuner and Fox Tuner.

## Source status

The latest local development package is **Alpha 5**. It contains the complete Android project plus the Poco F6 runtime cutout-placement change and device research profile. Download the Alpha 5 source ZIP from the active development conversation.

The repository's original `UniversalDynamicIsland-alpha3.tar.xz` remains the older archived baseline. The latest Poco F6 geometry additions are also committed as readable source files under `UniversalDynamicIsland/app/src/main/java/dev/udi/` and `docs/DEVICE_PROFILE_PERIDOT.md`. The full Alpha 5 source-tree import into GitHub is still pending.

## PenguinOS port audit

See [docs/PENGUINOS_PORT_AUDIT.md](docs/PENGUINOS_PORT_AUDIT.md) for the upstream celerity source audit, original feature map, native SystemUI adapter boundary, Magisk/KernelSU deployment design, and release gates.

## Build

Requirements: JDK 17, Android SDK platform 35, Android build tools 35.0.0 and Gradle 8.9+.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug
```

## Poco F6 device profile

See [docs/DEVICE_PROFILE_PERIDOT.md](docs/DEVICE_PROFILE_PERIDOT.md). The portable runtime reads cutout bounds from Android WindowInsets instead of hard-coding ROM overlay dimensions.

## Important limitations

This is an alpha source project, not a verified device-ready APK. Native status-bar icon overlap, lockscreen/doze, shade and Recents parity need ROM-specific SystemUI adapters. No APK has been compiled or tested on physical hardware in this environment.
