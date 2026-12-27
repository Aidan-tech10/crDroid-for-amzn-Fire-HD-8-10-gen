# crDroid for Amazon Fire HD 8 (10th Gen) — Onix / KFONWI

This repository now includes a **standalone Android updater APK** for browsing and downloading existing Doze-off crDroid Treble GSI releases. The APK is designed to be installed on an existing Android ROM; it does not require building or replacing a system image.

## Standalone updater APK

The app source is in `app/`. It runs as a normal installable Android app and:

- Checks Doze-off's public GitHub Releases API.
- Shows release notes, dates, and available image assets.
- Classifies ARM64, A-only/A-B layout, GAPPS/microG/Vanilla flavor, and compressed image formats.
- Warns when an asset is an A/B image rather than the Fire HD 8's A-only layout.
- Downloads only from the expected Doze-off repository and verifies GitHub's SHA-256 digest and published byte count.
- Preserves compressed downloads and never installs or flashes them.

GitHub Actions builds a debug APK and publishes it as the workflow artifact named `onix-crdroid-gsi-updater-debug`. Open the [Android APK build workflow](https://github.com/Aidan-tech10/crDroid-for-amzn-Fire-HD-8-10-gen/actions/workflows/android-apk.yml), open the latest successful run, and download that artifact.

To build locally with JDK 17, Android SDK Platform 35, and Gradle 8.9:

    gradle --no-daemon :app:assembleDebug

The APK output is `app/build/outputs/apk/debug/app-debug.apk`.

## Important KFONWI compatibility warning

The Fire HD 8 10th Gen (KFONWI / Onix) uses an ARM64 A-only legacy partition layout. The latest Doze-off crDroid 13.1 Android 17 release currently publishes `arm64-ab` GAPPS and Vanilla assets. Those are A/B variants, not matching A-only assets for this tablet. The app labels this mismatch and does not call them installable.

An ARM64 A-only filename would only be a *partition-layout candidate*, not proof that the GSI will boot or that hardware will work. Partition size, vendor/VNDK compatibility, boot image, AVB, filesystem, and rollback must be checked separately.

Compressed `.img.xz` and `.img.gz` downloads stay compressed. Use `scripts/decompress-gsi.sh` only to decompress a verified archive on a computer; that script does not flash or validate compatibility.

## Optional Settings integration

The repository also retains a crDroid Settings fragment integration under `src/com/onyx/updater/` and `patches/`. This requires rebuilding the Android Settings component as part of a crDroid source tree. It is not required for the standalone APK.

From the Android source root:

    bash /path/to/crDroid-for-amzn-Fire-HD-8-10-gen/scripts/integrate-updater-settings.sh

## Device-specific build experiment

Pinned Onix/MT8168 device-source references remain in `manifests/onyx.xml`. That older lane is not required to use the standalone updater and is not a completed or flashable ROM build.

## Validation

GitHub Actions runs static updater/manifest checks and a separate Gradle APK build. CI does not certify a GSI or test it on KFONWI. Do not flash anything from this repository until the exact image and recovery/rollback path are validated.
