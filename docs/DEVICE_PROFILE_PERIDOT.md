# Poco F6 (peridot) device research profile

This is a compatibility profile, not a set of dimensions to hard-code into the portable overlay.

## Enumerated branches

| Repository | Branches returned by GitHub |
|---|---|
| peridot-dev/android_device_xiaomi_peridot | fingerprint, fourteen, lineage-21-20240722, lineage-21-20240810, lineage-21-oss-display, lineage-21, lineage-22.2, lineage-23.0-20251004, lineage-23.0, lineage-23.2, sixteen-qpr2, staging/lineage-21 |
| xiaomi-8635-clo/device_xiaomi_peridot-CLO | Neoteric-17 |
| khargosxh18/android_device_xiaomi_peridot | CP2A, dolby-stock, infx, los, luna, sakura-16.3, wip/xpe, xpe-20.0, xpe-20.2 |
| khargosxh18/android_kernel_xiaomi_sm8635 | 16, 17, lineage-23.2, test, testt/2/chidoriii, testtt/3/thetam |

Branch enumeration is not a full historical commit-by-commit audit. Device overlay trees were compared on multiple Android release branches; the resource facts below were verified from fetched files.

## Verified geometry: khargosxh18 device repo, CP2A

- `overlay/FrameworkOverlayPeridot/res/values/config.xml`
  - `config_mainBuiltInDisplayCutout` = `M 0,0 H -33 V 106 H 33 V 0 H 0 Z`
  - AOSP documents this path in display coordinates, pixel units, with origin at the centre-top. The configured cutout path is 66 px wide and 106 px tall in that overlay coordinate space.
- `overlay/FrameworkOverlayPeridot/res/values/dimens.xml`
  - status_bar_height_default = 115px
  - status_bar_height_portrait = 115px
  - rounded_corner_radius, _top and _bottom = 108px
  - rounded_corner_content_padding = 50px
- `overlay/SystemUIOverlayPeridot/res/values/dimens.xml`: pixel_pitch = 56.96 microns/pixel.
- `overlay/SystemUIOverlayPeridot/res/values/config.xml`: doze_display_state_supported = true; config_keyguardRefreshRate = 120.

## CLO Neoteric-17 comparison

The CLO repo's `overlay/FrameworkOverlayPeridot/res/values/dimens.xml` confirms 115px status-bar heights and 108px corner radii. Its SystemUI overlay additionally defines status_bar_padding_start = 18px and config_aodMaxRefreshRate = 60. These are ROM overlay choices, not universal app constants.

## UDI implementation decision

The portable overlay obtains display dimensions and the active DisplayCutout from runtime WindowInsets. It aligns the capsule to the actual cutout centre and enables drawing into the display cutout area on supported Android releases. It deliberately does not compile in the observed 66x106 cutout, 115px status bar, 108px corner radius or 18px status-bar padding. Runtime geometry wins because ROMs, display modes, orientation and scaling can differ.

## Kernel repository relevance

The SM8635 kernel is relevant to hardware-facing diagnostics such as thermal zones, cpufreq policies, display driver nodes and device-tree configuration. None of these are required to position a floating UI. UDI must not read or write kernel nodes just to render the island; optional kernel-facing extensions should be isolated, read-only and outside the notification/media path. Thermal/cpufreq tuning is not UDI's scope.

## Native adapter boundary

Device overlays do not provide a universal public API for injecting a third-party app into SystemUI. Exact status-bar icon overlap, keyguard/doze, shade and Recents parity still require an adapter compiled against each ROM's own SystemUI/framework source. The portable APK remains independent of that adapter.

## Sources

- https://github.com/peridot-dev/android_device_xiaomi_peridot
- https://github.com/xiaomi-8635-clo/device_xiaomi_peridot-CLO
- https://github.com/khargosxh18/android_device_xiaomi_peridot
- https://github.com/khargosxh18/android_kernel_xiaomi_sm8635
