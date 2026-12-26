# Amazon Fire HD 8 10th Gen — Onyx / Onix

| Item | Value |
|---|---|
| Retail model | Fire HD 8 10th Gen (2020), regular model |
| Model identifier | KFONWI |
| Upstream source codename | `onix` |
| SoC | MediaTek MT8168 |
| Architecture | ARM64 |
| Original OS | Fire OS 7 / Android 9 |
| Android 17 hardware baseline | LineageOS 24.0 public device tree |

## Real upstream device source

The LineageOS device wiki lists KFONWI as supported by LineageOS 24.0 (Android 17). The upstream device tree is `LineageOS/android_device_amazon_onix`, with its shared MT8168 tree, MediaTek/Amazon hardware repositories and MT8168 kernel pinned in `manifests/onyx.xml`.

This is a device-specific Android source lane. It is distinct from a generic Treble GSI. The device tree is maintained upstream for LineageOS; using it with crDroid is a port and must be built/tested before it can be considered supported.

## Proprietary vendor files

Amazon proprietary binaries are not committed here. After syncing the source, run the upstream extraction script against the exact tablet running a compatible build:

```bash
source build/envsetup.sh
breakfast onix
cd device/amazon/onix
adb root
./extract-files.py
```

Do not copy blobs from other Fire generations or unrelated MediaTek devices.

## Partition and installer warning

The device has previously been observed to use a legacy, non-dynamic partition arrangement; DSU Sideloader reported that dynamic partitions are unsupported. The upstream device configuration records boot, cache, recovery, system and vendor partition sizes, but live partition data must be re-read before installation because firmware and previous modifications can change the state.

Do not use generic GSI logical-partition commands on this tablet. Do not allow the updater to flash a raw `.img` until a device-specific recovery/bootloader install path, image size, integrity check and rollback method have been tested.

## Required validation before release

- Clean crDroid 17.0 build succeeds using the pinned source manifest.
- Generated package contents and partition targets are inspected.
- Exact KFONWI partition map and image sizes are checked.
- Recovery backup and restore are tested.
- Boot, Wi-Fi, Bluetooth, audio, graphics, touch, storage, suspend/resume and SELinux are tested.
- OTA/updater installation and rollback are tested before enabling updater installation.
