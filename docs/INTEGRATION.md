# Doze-off GitHub GSI updater integration

## Implemented in this branch

- Reads the public Doze-off GitHub Releases API (up to 50 releases).
- Shows release name, tag, date, prerelease state, changelog, and eligible image assets.
- Offers raw .img, .img.xz, and .img.gz assets from the expected Doze-off repository only.
- Downloads over HTTPS into app-scoped Downloads and reports progress.
- Requires GitHub's asset-level SHA-256 digest. Missing or mismatched digests cause the download to be rejected.
- Deletes incomplete downloads and only finalizes a file after verification.
- Provides an integration script and patch to add the updater entry under Settings > System in the crDroid Android 17 Settings tree.

## Integrate into the Android source tree

From the Android source root, run:

    bash /path/to/crDroid-for-amzn-Fire-HD-8-10-gen/scripts/integrate-updater-settings.sh

Or set ANDROID_BUILD_TOP to the source root. The script copies the Java sources into packages/apps/Settings/src/com/onyx/updater and applies the System dashboard preference patch. It checks that the Settings manifest already has INTERNET permission before proceeding.

The patch is based on the crDroid Settings 17.0 system_dashboard_fragment.xml layout. Review the patch output if your checked-out Settings tree has diverged. The integration script is safe to re-run: it refreshes source files and avoids inserting the preference twice.

## Automatic installation is intentionally not implemented

A raw GSI image is not a recovery OTA ZIP. Do not pass it to RecoverySystem.installPackage(), write over a mounted system filesystem, or assume dynamic partitions/DSU exist.

No safe, tested GSI installation and rollback handoff has been established for the Fire HD 8 10th Gen Onix. Therefore this updater has no Install, Flash, or Reboot-to-install action. A verified download does not establish device compatibility.

Before adding an installer, a maintainer must verify the exact image variant and partition sizes, re-check the live partition map and bootloader/recovery behavior, design a recoverable rollback procedure, and test it on a spare device.

## Runtime/build requirements

AndroidX Preference and AppCompat must be available. No storage permission is needed: files use app-scoped external Downloads with an internal fallback. The Settings manifest already includes INTERNET in the upstream crDroid Android 17 tree. The source has not yet been compiled against the full Android source tree or run on an Onix tablet.
