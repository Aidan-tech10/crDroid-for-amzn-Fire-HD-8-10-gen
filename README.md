# Onyx crDroid GSI updater integration

This repository contains an **integration scaffold** for adding a GitHub Releases-based updater entry to crDroid's Settings app for the Amazon Fire HD 8 10th Gen (Onyx).

## Update source

- Repository: [Doze-off/crdroid_gsi_treble](https://github.com/Doze-off/crdroid_gsi_treble)
- Release API: `https://api.github.com/repos/Doze-off/crdroid_gsi_treble/releases`

## What is included

- `GitHubGsiReleaseRepository.java`: queries GitHub Releases and parses release notes, assets, and SHA-256 digests when GitHub supplies them.
- `OnyxSystemUpdaterFragment.java`: UI integration starting point for a System Updater screen.
- `res/xml/onyx_system_updater.xml`: preference screen resource.
- `AndroidManifest-permissions.xml`: manifest permission snippet.
- `docs/INTEGRATION.md`: where the files belong and what remains to be implemented.

## Important status

This is **source scaffolding, not a finished updater and not a flashable ROM**. It has not been compiled against your exact crDroid Android 17 source checkout. The fragment is an integration starting point and may need API/import adjustments to match the Settings tree you build.

The release checker can discover and download release assets. It deliberately does **not** flash a raw `.img` file. Android recovery's OTA installer expects a recovery-compatible OTA package, not a raw GSI system image. A safe Onyx installation backend must be implemented and tested separately against the device's actual partition layout and boot/recovery workflow.

Do not flash an asset just because it appears in the release list. Confirm that it is the correct A-only/ARM64 GSI variant for the device, and verify a trusted checksum or maintainer signature before installation. If a release has no published SHA-256 digest, the client reports that remote integrity metadata is unavailable rather than claiming verification.

## Upstream context

crDroid maintains its own Android 17 Settings and crDroid Settings repositories. This scaffold is intended to be adapted into the matching source tree, not copied blindly over upstream updater components.
