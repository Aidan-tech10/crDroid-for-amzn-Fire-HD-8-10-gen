# crDroid for Amazon Fire HD 8 (10th Gen) — Onyx / KFONWI

This repository tracks a device-specific crDroid 17.0 port and a separate Doze-off TrebleDroid GSI updater integration.

## Device build direction

The device-specific source lane uses crDroid Android 17 with the public LineageOS 24.0 Onix hardware stack. Upstream codename: onix; retail model KFONWI; SoC MT8168. The pinned device, common, kernel, and hardware projects are listed in manifests/onyx.xml.

## GitHub GSI updater

The updater source is in src/com/onyx/updater/. It queries Doze-off's public Releases API, displays release notes and eligible image assets, downloads .img/.img.xz/.img.gz files, and verifies GitHub's published SHA-256 digest. Downloads go to app-scoped Downloads.

To add the updater entry under Settings > System in a synced crDroid Android 17 source tree, run:

    bash /path/to/crDroid-for-amzn-Fire-HD-8-10-gen/scripts/integrate-updater-settings.sh

The integration script copies the updater sources into packages/apps/Settings, adds the System dashboard preference, and registers the fragment in SettingsGateway. See docs/INTEGRATION.md.

Automatic installation is deliberately disabled. A raw GSI image is not a recovery OTA ZIP, and a safe Onix-specific flashing/rollback method has not been validated. This project does not claim a flashable updater or compiled ROM feature until the full Android build and device testing succeed.

## Source preparation

On a Linux x86-64 host with Android build dependencies and Google's repo tool, clone this repository and run scripts/prepare-source.sh as documented in build/README.md. Extract proprietary blobs from the matching tablet after syncing, then build the Onix target.

## Separate GSI lane

Doze-off's generic GSI project is https://github.com/Doze-off/crdroid_gsi_treble. It is separate from the device-specific Onix ROM port. Do not infer compatibility merely because an image is arm64.

## Validation and safety

Run scripts/validate-project.sh for manifest and shell checks. GitHub Actions validation does not compile Android or certify a ROM. Do not flash any build until image format, partition requirements, recovery path, boot behavior, and hardware functions have been validated.
