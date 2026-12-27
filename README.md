# crDroid for Amazon Fire HD 8 (10th Gen) — Onix / KFONWI

This repository contains a Settings-integrated browser/downloader for existing Doze-off crDroid Treble GSI releases, plus an earlier device-specific source-port experiment. The current practical direction is to use existing GSI releases rather than compile a complete crDroid ROM.

## GSI updater

The updater lives in `src/com/onyx/updater/`. It reads Doze-off's public GitHub Releases API, displays release notes and assets, classifies common image variants, downloads verified assets, and checks both GitHub's published SHA-256 digest and expected byte count.

Upstream release repository: https://github.com/Doze-off/crdroid_gsi_treble

Integrate into a synced crDroid Android 17 source tree:

    bash /path/to/crDroid-for-amzn-Fire-HD-8-10-gen/scripts/integrate-updater-settings.sh

The updater is download-only. It does not flash or install images.

## Important KFONWI compatibility warning

The Fire HD 8 10th Gen (KFONWI / Onix) uses an ARM64 A-only legacy partition layout. The latest Doze-off crDroid 13.1 Android 17 release currently publishes `arm64-ab` GAPPS and Vanilla assets. Those are A/B variants, not matching A-only assets for this tablet. The app labels this mismatch and does not call them installable.

An ARM64 A-only filename would only be a *partition-layout candidate*, not proof that the GSI will boot or that hardware will work. Partition size, vendor/VNDK compatibility, boot image, AVB, filesystem, and rollback must be checked separately.

Compressed `.img.xz` and `.img.gz` downloads stay compressed. They are not flashable images until separately decompressed and inspected.

## Device-specific build experiment

The repository retains pinned Onix/MT8168 device-source references in `manifests/onyx.xml`. That lane is not required to use the existing GSI updater and is not a completed or flashable ROM build.

## Validation

Run `scripts/validate-project.sh`. CI does not compile Android Settings, build a ROM, certify a GSI, or test the tablet. Do not flash anything from this repository until the exact image and recovery/rollback path are validated.
