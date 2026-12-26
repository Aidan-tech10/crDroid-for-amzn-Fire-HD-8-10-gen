# Android 17 crDroid GSI build

This repository is the **project overlay and build recipe**, not a vendored copy of Android. The Android source is fetched by Google's `repo` tool from the crDroid manifest. Keeping the multi-gigabyte platform checkout out of this Git repository is intentional.

## Current source target

- ROM source: `https://github.com/crdroidandroid/android`
- Branch: `17.0`
- Intended upstream GSI base: `https://github.com/Doze-off/crdroid_gsi_treble`
- Android generation: Android 17 / API 37
- Device target: generic ARM64 GSI, with Onyx compatibility work tracked separately.

**Important:** Do not infer a flashable Fire HD 8 build from the generic ARM64 target. The Fire HD 8 10th Gen (onyx / KFONWI) has a legacy, non-dynamic partition layout according to the testing recorded for this project. The Doze-off example commands use logical-partition operations and are not safe to copy to this tablet.

## Build host

Use a case-sensitive Linux filesystem and a Linux x86-64 build host. A full Android source checkout and build requires substantially more memory and storage than a typical 16 GB laptop can comfortably provide. Do not run the full build on the tablet.

## Source initialization

Run `scripts/prepare-source.sh /path/to/crdroid17`. The script initializes the crDroid 17.0 manifest and syncs upstream Android projects. It deliberately does not guess a GSI local-manifest branch: a matching Android 17 Treble manifest must be reviewed and pinned before the GSI product can be built.

## Build

After the source and a verified GSI product configuration are present:

1. Enter the source checkout.
2. Source `build/envsetup.sh`.
3. Run `lunch` and select the verified ARM64 GSI product for the synced manifest.
4. Set `TARGET_PRODUCT` to that exact product name.
5. Run this repository's `scripts/build-systemimage.sh`.

The script builds only `systemimage`. It does not flash a device, modify partitions, or claim Onyx compatibility.

## Missing inputs before a reproducible GSI build

- A verified Android 17 Treble/GSI local manifest compatible with crDroid 17.0.
- The exact product name and build variant supplied by that manifest.
- A pinned Doze-off patch set / source revision. The Doze-off repository currently documents its GSI and flashing guidance, but its visible root is not a complete standalone Android source checkout.
- Build-host validation and a successful clean build log.

See [Onyx device status](../device/onyx/README.md) before considering any tablet installation.
