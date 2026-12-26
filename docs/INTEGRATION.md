# Integrating the Onyx updater scaffold

Target upstream trees:
- crDroid Android 17 Settings: https://github.com/crdroidandroid/android_packages_apps_Settings/tree/17.0
- crDroid Settings extensions: https://github.com/crdroidandroid/android_packages_apps_crDroidSettings/tree/17.0

## Files

| This repository | Purpose |
| --- | --- |
| `src/com/onyx/updater/GitHubGsiReleaseRepository.java` | GitHub Releases API parsing |
| `src/com/onyx/updater/OnyxSystemUpdaterFragment.java` | Preference UI starting point |
| `res/xml/onyx_system_updater.xml` | Preference resource |
| `integration/AndroidManifest-permissions.xml` | INTERNET permission snippet |

## Required integration work

1. Port the Java classes into the Settings module's actual source/resource layout.
2. Add the INTERNET permission to the Settings app manifest.
3. Register the fragment in the branch's Settings navigation/search/indexing structure so it appears under **Settings → System → System updater**.
4. Adapt imports, preference APIs, threading/lifecycle behavior, and strings to the exact crDroid 17.0 branch.
5. Add a proper release list/detail UI with asset selection, download progress, cancellation, and persistent notification handling.
6. Download to app-private storage, enforce HTTPS, handle redirects safely, and compare the downloaded file's SHA-256 against the release's trusted published digest or maintainer signature.
7. Add tests for malformed release JSON, missing digests, network errors, and incompatible assets.

## Installation backend is intentionally absent

Do not call `RecoverySystem.installPackage()` with a raw `.img`: it expects a recovery-installable OTA package. Do not overwrite a mounted system partition from the running OS.

Before adding an install/reboot button, implement and validate an Onyx-specific recovery or bootloader handoff. Verify the exact partition map, image format, slot scheme, bootloader commands, and recovery behavior on the target tablet. The device has previously reported that it does not support dynamic partitions, so do not assume DSU or logical-partition flashing works.

## Build and validation

This scaffold has not been compiled. Build it only after porting it into a complete crDroid Android 17 source tree and resolving the branch-specific Settings integration. A successful source build still does not establish that a GSI image is safe to flash on Onyx.
