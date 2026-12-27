# Doze-off GitHub GSI updater integration

## Current behavior

- Reads up to 50 releases from the public Doze-off GitHub Releases API.
- Shows release names, tags, dates, prerelease state, changelogs, and image assets.
- Identifies common GSI filename metadata: ARM64, A-only vs A/B, GAPPS/microG/Vanilla, and compressed vs uncompressed format.
- Highlights ARM64 A-only assets as *partition-layout candidates* for Onix. This is not proof of compatibility.
- Downloads only assets hosted by the expected Doze-off repository over HTTPS.
- Requires GitHub's asset-level SHA-256 digest and checks both the downloaded byte count and SHA-256.
- Deletes incomplete or mismatched downloads and only finalizes a file after verification.
- Saves files in app-scoped Downloads.
- Includes a Settings System dashboard entry and gateway registration.

## Critical compatibility finding

The Fire HD 8 10th Gen (KFONWI / Onix) uses an ARM64, legacy A-only partition layout. The latest Doze-off release observed during implementation is **crDroid 13.1 / Android 17 QPR0**, published 2026-12-02. Its published assets are named:

- `crDroid-13.1-GSI_treble_arm64-ab-GAPPS-20261202.img.xz`
- `crDroid-13.1-GSI_treble_arm64-ab-VANILLA-20261202.img.xz`

Both are marked `arm64-ab`, so neither is the matching A-only layout for this tablet. The updater must show them as A/B mismatches and must never describe them as ready to install. Older releases may use different filename conventions; unknown variants are reported as unknown, not guessed.

Even a future ARM64 A-only asset is only a candidate. Before any installation work, verify the actual image's partition requirements, filesystem/image format, VNDK/vendor compatibility, kernel and boot configuration, AVB behavior, and a tested recovery/rollback path for the exact KFONWI.

## Compressed assets

The updater downloads `.img.xz` and `.img.gz` assets *as compressed files*. It does not decompress them and does not treat the compressed archive as a flashable `.img`. The user must not flash these downloads. Decompression and image inspection are separate steps that still need validation.

## Integrate into Android source

From the Android source root:

    bash /path/to/crDroid-for-amzn-Fire-HD-8-10-gen/scripts/integrate-updater-settings.sh

Or set `ANDROID_BUILD_TOP`. The script copies all updater Java sources into `packages/apps/Settings/src/com/onyx/updater` and applies the Settings dashboard/gateway patch. It checks for INTERNET permission and dry-runs the patch before applying it.

## Automatic installation is intentionally not implemented

A raw GSI image is not a recovery OTA ZIP. Do not pass it to `RecoverySystem.installPackage()`, write over a mounted system filesystem, or assume DSU/dynamic partitions exist.

No safe, tested GSI installation and rollback handoff has been established for the Fire HD 8 10th Gen Onix. Therefore this updater has no Install, Flash, or Reboot-to-install action.

## Validation limits

GitHub Actions checks project structure, shell syntax, updater metadata rules, and patch format. It does not compile the Java sources against the complete crDroid 17 Settings tree, build Android, validate the downloaded image, or test it on KFONWI hardware. Those remain required before calling this a working device updater.
