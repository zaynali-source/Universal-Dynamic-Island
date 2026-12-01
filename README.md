# Universal Dynamic Island

Portable Android Dynamic Island project inspired by the PenguinOS Dynamic Island architecture.

## Source bundle

Download [`UniversalDynamicIsland-alpha3.tar.xz`](UniversalDynamicIsland-alpha3.tar.xz) from this repository and extract it with:

```sh
tar -xJf UniversalDynamicIsland-alpha3.tar.xz
```

The archive contains the Android Gradle project, app source, documentation, and Magisk/KernelSU module template.

## Status

**Alpha 3 source only.** No APK is published or device-tested yet. Native SystemUI integration and several event providers remain incomplete. The module template is not ready to flash until an APK is built and staged. See `docs/PORT_STATUS.md` inside the extracted source tree.

## Upstream reference

The renderer architecture was studied against the PenguinOS `celerity` branch. This project uses an independent app-owned event model and does not claim full native SystemUI parity.
