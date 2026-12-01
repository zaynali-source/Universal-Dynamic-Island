# PenguinOS Dynamic Island port: source audit and adapter plan

Status: source audit committed as the first implementation milestone. This is not a claim that a flashable ZIP or APK is built.

## Upstream audited

- Repository: https://github.com/Project-PenguinOS/penguin_packages_apps_PenguinSystemUI
- Branch: `celerity`
- Audited tree commit: `b37253a73d2fe871a68541a0c0b4c6da5e59b904`
- Build target: `PenguinSystemUI` Android app, platform APIs, privileged, platform certificate, installed under system_ext, and overrides AOSP SystemUI (see upstream `Android.bp`).

The implementation is not a self-contained overlay view. Its runtime is wired into the SystemUI process through Dagger, SystemUI lifecycle and status-bar/keyguard view binders. Copying only the Compose UI classes into an ordinary APK will not reproduce those capabilities.

## Original feature areas found in the upstream tree

- Status-bar island attachment and status-icon overlap handling:
  `.../popups/ui/binder/DynamicIsland.kt`
- Lock-screen attachment and doze gating:
  `.../popups/ui/binder/KeyguardDynamicIslandViewBinder.kt`
- Per-display lifecycle and chip state:
  `.../popups/ui/viewmodel/DynamicIslandChipsViewModelStore.kt`,
  `DynamicIslandChipsViewModel.kt`
- System event collection and mapping:
  `SystemEventPopupChipsViewModel.kt`,
  `SystemEventPopupMapper.kt`
- Compose rendering and gestures:
  `.../popups/ui/compose/StatusBarDynamicIslandContainer.kt`,
  `StatusBarDynamicIslandChip.kt`, `PopupSurface.kt`, `IslandCardStack.kt`
- Media controls and artwork:
  `.../dynamicisland/media/**`, including `MediaControlChipViewModel.kt`,
  `MediaControlPopup.kt`, `CosMediaCard.kt`, and `LyricsCard.kt`
- Feature settings:
  `.../popups/shared/DynamicIslandFeatureSettings.kt`

Feature setting keys in upstream include the master island setting plus battery, unlock, Bluetooth, calls, notifications, ongoing activities, hotspot, VPN, ringer, clipboard, timer, audio recording, now playing, recent apps, media controls, screen recording, alarms, flashlight, stopwatch, live updates, live scores, lyrics, popup colour mode, and lockscreen. Preserve these semantics when implementing adapters; do not invent a parallel incompatible settings contract.

## Port architecture

### 1. Portable companion APK (all ROMs)
- Own package and process; no replacement of SystemUI.
- Runtime cutout and display geometry from WindowInsets/DisplayCutout; no hard-coded peridot dimensions.
- User-controlled master enable, pill width/height/radius and feature switches.
- NotificationListenerService for notifications and promoted ongoing notifications where Android exposes them; MediaSessionManager for playback; system broadcasts/callbacks for battery, charging, ringer, Bluetooth and screen state.
- Foreground overlay service only as a compatibility fallback. Explicit overlay permission and notification-listener access must be granted by the user.
- Overlay cannot truthfully claim native SystemUI parity: it cannot safely hide native status icons, bind into keyguard/doze, or obtain privileged SystemUI-only event sources on an arbitrary ROM.

### 2. Root integration adapters (Magisk + KernelSU)
- Shared module payload and install scripts, with manager-specific service entrypoints only where required.
- Detect Android version, ABI, active SystemUI package/path and ROM identity at install/runtime.
- Never blindly replace the ROM's SystemUI APK. Never patch an unknown APK in-place.
- Native mode must be a ROM-specific SystemUI/framework patch compiled against that ROM's exact source and resources. The PenguinOS adapter is a reference implementation, not a binary drop-in for Evolution X.
- Root module may deploy a compatible adapter and configuration, but should fall back to companion overlay if compatibility checks fail. Provide uninstall/disable rollback.
- Keep root operations limited to deployment and settings; do not require Zygisk or LSPosed.

### 3. PenguinOS adapter boundary

A real native adapter needs the target ROM's equivalents for:
- status-bar island injection point and status icon bounds/visibility lifecycle;
- keyguard status-bar binding and doze state;
- Dagger/SystemUI startable registration and per-display lifecycle;
- media/session, notification, alarm, flashlight, timer, call and system-event providers;
- resource IDs, Compose/SystemUI dependencies and privileged permissions.

Evolution X source must be checked before generating a native patch. PenguinOS source imports alone are not a safe patch for Evo.

## Peridot profile

Use `docs/DEVICE_PROFILE_PERIDOT.md` only as device research. The app must continue to use runtime WindowInsets and DisplayCutout geometry. The Poco F6 cutout/status bar values documented there are ROM overlay observations, not portable constants.

## Build and release gates

A release ZIP is not ready until all of these pass:
1. Gradle unit tests and Android APK build.
2. ZIP structure and shell syntax validation for both Magisk and KernelSU installation paths.
3. Clean install, update, disable and uninstall tests.
4. Overlay permission denial/regrant and notification listener denial/regrant tests.
5. Screen rotation, display-size/density changes, cutout alignment and multi-window checks.
6. Calls, notification progress, media controls, battery/charging, Bluetooth, ringer, clipboard, timer, screen recording, lockscreen and doze behavior tests.
7. SystemUI crash/bootloop recovery and verified fallback on an unsupported ROM.

No APK or ZIP is represented as built or device-tested by this audit.
