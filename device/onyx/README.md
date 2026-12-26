# Amazon Fire HD 8 10th Gen — Onyx

| Item | Known project value |
|---|---|
| Retail model | Fire HD 8 10th Gen (2020), regular model |
| Model identifier | KFONWI |
| Device codename | onyx |
| SoC | MediaTek MT8168 |
| Architecture | ARM64 |
| Original OS | Fire OS 7 / Android 9 |
| Project goal | Test an Android 17 crDroid Treble GSI, only after compatibility checks |

## This is not yet a device tree

No validated Onyx-specific `BoardConfig.mk`, product makefile, init scripts, fstab, SELinux policy, kernel source/config, vendor manifest, or proprietary vendor blob set is currently present in this repository. Those files must come from verified device sources or be developed and tested against the tablet. They must not be fabricated from another Fire model.

## Partition and installer warning

The device has previously been observed to use a legacy, non-dynamic partition arrangement; DSU Sideloader reported that dynamic partitions are unsupported. Older partition observations included a dedicated system partition and vendor partition. Re-read the live partition table before any installation because layouts can vary with firmware and prior modifications.

Do not use the Doze-off README's `reboot fastboot`, `delete-logical-partition`, `create-logical-partition`, or `vbmeta_system` sequence on Onyx unless the exact command is independently confirmed for this tablet. Never enable an updater install action based only on the existence of a downloadable `system.img`.

## Required device bring-up evidence

- Exact current bootloader/fastboot mode and partition map.
- Current boot, recovery, vendor and vbmeta images backed up.
- Verified system image format, filesystem, size and partition capacity.
- Vendor VNDK level and Treble compatibility report.
- Kernel/vendor compatibility test results.
- Working recovery-based installation path that can restore the previous system.
- Boot, Wi-Fi, Bluetooth, audio, graphics, touch, storage, suspend/resume and SELinux test logs.

Until these exist, this directory is documentation only and the build must not be advertised as Onyx-ready.
