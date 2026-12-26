# Verified upstream source dependencies

The Fire HD 8 (2020) is listed by the LineageOS device wiki as codename **onix**, model **KFONWI**, SoC **MT8168**, with Android 17 / LineageOS 24.0 support. This project uses the public LineageOS 24.0 device stack as the hardware baseline for a crDroid 17.0 port.

## Immutable source revisions

The projects below are pinned to exact upstream commit IDs in `manifests/onyx.xml`, rather than floating branches:

| Project | Local path | Purpose |
|---|---|---|
| LineageOS/android_device_amazon_onix | device/amazon/onix | Device product, BoardConfig, init, overlays, extraction |
| LineageOS/android_device_amazon_mt8168-common | device/amazon/mt8168-common | Shared MT8168 configuration |
| LineageOS/android_device_mediatek_sepolicy_vndr | device/mediatek/sepolicy_vndr | MediaTek vendor SELinux policy |
| LineageOS/android_hardware_amazon | hardware/amazon | Amazon hardware support |
| LineageOS/android_hardware_mediatek | hardware/mediatek | MediaTek hardware support |
| LineageOS/android_kernel_amazon_mt8168 | kernel/amazon/mt8168 | MT8168 kernel source |

The onix device tree depends on the common tree. The common tree declares the MediaTek SELinux, Amazon hardware, MediaTek hardware and MT8168 kernel dependencies. This manifest makes those dependencies explicit and reproducible.

## Proprietary files

The manifest does not redistribute Amazon proprietary binaries. Extract them from the exact target tablet/firmware using the upstream device tree's extraction script. Keep the resulting `vendor/amazon/onix` files out of this project unless redistribution rights are clear.

## Porting boundary

This is an upstream LineageOS 24.0 hardware stack, not a crDroid-maintained Onyx device tree. It is a credible Android 17 starting point, but still needs a successful clean crDroid build and hardware validation before it can be called a working crDroid port.

## GSI is a separate target

The Doze-off TrebleDroid repository remains the requested GSI reference. It is not a replacement for the Onyx device tree and does not provide a verified local manifest for this crDroid branch. This repository has a device-targeted Onyx source lane; the generic GSI lane remains separate.
