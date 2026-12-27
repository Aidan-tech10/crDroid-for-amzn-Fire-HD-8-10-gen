# Doze-off GitHub GSI updater integration

## Preferred path: standalone APK (no system image rebuild)

The `app/` directory is a normal Android application. It can be installed on the existing LineageOS/crDroid system without rebuilding or replacing the system image. GitHub Actions builds a debug APK and uploads the artifact as `onix-crdroid-gsi-updater-debug`.

The app:
- Reads up to 50 releases from the public Doze-off GitHub Releases API.
- Shows release names, tags, dates, prerelease state, changelogs, and image assets.
- Identifies common GSI filename metadata: ARM64, A-only vs A/B, GAPPS/microG/Vanilla, and compressed vs uncompressed format.
- Highlights ARM64 A-only assets as *partition-layout candidates* for Onix. This is not proof of compatibility.
- Downloads only assets hosted by the expected Doze-off repository over HTTPS.
- Requires GitHub's asset-level SHA-256 digest and checks both the downloaded byte count and SHA-256.
- Deletes incomplete or mismatched downloads and only finalizes a file after verification.
- Saves files in app-scoped Downloads.
- Does not install, flash, repartition, or reboot.

Build locally with JDK 17, Gradle 8.9, and Android SDK Platform 35:

    gradle --no-daemon :app:assembleDebug

## Critical compatibility finding

The Fire HD 8 10th Gen (KFONWI / Onix) uses an ARM64, legacy A-only partition layout. The latest Doze-off release observed during implementation is **crDroid 13.1 / Android 17 QPR0**, published 2026-12-02. Its published assets are named:

- `crDroid-13.1-GSI_treble_arm64-ab-GAPPS-20261202.img.xz`
- `crDroid-13.1-GSI_treble_arm64-ab-VANILLA-20261202.img.xz`

Both are marked `arm64-ab`, so neither is the matching A-only layout for this tablet. The app shows them as A/B mismatches. Older releases may use different filename conventions; unknown variants are reported as unknown, not guessed.

Even a future ARM64 A-only asset is only a candidate. Before any installation work, verify the actual image's partition requirements, filesystem/image format, VNDK/vendor compatibility, kernel and boot configuration, AVB behavior, and a tested recovery/rollback path for the exact KFONWI.

## Compressed assets

The app downloads `.img.xz` and `.img.gz` assets *as compressed files*. It does not decompress them and does not treat the compressed archive as a flashable `.img`. The host-side `scripts/decompress-gsi.sh` helper decompresses a verified archive to a new file, preserves the original archive, and never flashes. Decompression still does not establish device compatibility.

## Optional Settings integration

The repository also contains a Settings fragment implementation under `src/com/onyx/updater/`. To integrate it into a full crDroid Android 17 source tree, run:

    bash /path/to/crDroid-for-amzn-Fire-HD-8-10-gen/scripts/integrate-updater-settings.sh

Or set `ANDROID_BUILD_TOP`. The script copies all updater Java sources into `packages/apps/Settings/src/com/onyx/updater` and applies the Settings dashboard/gateway patch. It checks for INTERNET permission and dry-runs the patch before applying it.

This Settings integration requires a full Android source tree and a rebuilt Settings app; it is not required for the standalone APK.

## Validation limits

GitHub Actions checks project structure, shell syntax, updater metadata rules, patch format, and compiles the standalone APK. It does not compile the Settings fragment against the complete crDroid 17 Settings tree, build Android, validate the downloaded image, or test it on KFONWI hardware. Those remain required before calling this a working device installer.
