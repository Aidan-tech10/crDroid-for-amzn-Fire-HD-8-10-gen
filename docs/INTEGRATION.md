# Doze-off GitHub GSI updater integration

## Implemented in this branch

- Reads the public Doze-off GitHub Releases API (up to 50 releases).
- Shows release name, tag, date, prerelease state, changelog, and eligible image assets.
- Offers raw .img, .img.xz, and .img.gz assets from the expected Doze-off repository only.
- Downloads over HTTPS into app-scoped Downloads and reports progress.
- Requires GitHub's asset-level SHA-256 digest. Missing or mismatched digests cause the download to be rejected.
- Deletes incomplete downloads and only finalizes a file after verification.

## Automatic installation is intentionally not implemented

A raw GSI image is not a recovery OTA ZIP. Do not pass it to RecoverySystem.installPackage(), write over a mounted system filesystem, or assume dynamic partitions/DSU exist.

No safe, tested GSI installation and rollback handoff has been established for the Fire HD 8 10th Gen Onix. Therefore this updater has no Install, Flash, or Reboot-to-install action. A verified download does not establish device compatibility.

Before adding an installer, a maintainer must verify the exact image variant and partition sizes, re-check the live partition map and bootloader/recovery behavior, design a recoverable rollback procedure, and test it on a spare device.

## Porting into crDroid Settings

Copy these sources into the crDroid 17 Settings app:
- src/com/onyx/updater/GitHubGsiReleaseRepository.java
- src/com/onyx/updater/GsiAssetDownloader.java
- src/com/onyx/updater/OnyxSystemUpdaterFragment.java

Merge the INTERNET permission from integration/AndroidManifest-permissions.xml into the Settings manifest.

Register OnyxSystemUpdaterFragment in the Settings System section, including the dashboard tile/provider and search indexing entries, using the exact navigation architecture of the checked-out crDroid 17.0 Settings tree. This repository does not vendor that upstream Settings source tree, so this branch does not claim the page is already reachable under Settings > System.

## Runtime/build requirements

AndroidX Preference and AppCompat must be available. No storage permission is needed: files use app-scoped external Downloads with an internal fallback. The source has not yet been compiled against the full crDroid Settings tree or run on an Onix tablet.
