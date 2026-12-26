# crDroid for Amazon Fire HD 8 (10th Gen) — Onyx / KFONWI

This repository is the project integration layer for a crDroid 17.0 (Android 17) port to the Amazon Fire HD 8 10th Gen. It also tracks the separately requested Doze-off TrebleDroid GSI updater integration.

## Current build direction

The primary, device-specific source lane uses crDroid's Android 17 manifest plus the public LineageOS 24.0 Onix hardware stack:

- Device codename in upstream source: `onix` (the project has historically referred to it as Onyx).
- Supported retail model: KFONWI.
- SoC: MediaTek MT8168.
- Device tree: `LineageOS/android_device_amazon_onix`.
- Common tree, kernel, hardware dependencies: pinned in [manifests/onyx.xml](manifests/onyx.xml).

The official LineageOS device wiki currently lists this model on Android 17 / LineageOS 24.0. This makes its device configuration a real, model-matched hardware starting point—not a guessed Fire tablet tree. It is still a LineageOS device tree being ported to crDroid; a successful clean crDroid build and device tests are required before calling the port functional.

## Get the source

On a Linux x86-64 build host with Android build dependencies and Google's `repo` tool installed:

```bash
git clone https://github.com/Aidan-tech10/crDroid-for-amzn-Fire-HD-8-10-gen.git
cd crDroid-for-amzn-Fire-HD-8-10-gen
bash scripts/prepare-source.sh "$HOME/android/crdroid-onix"
```

Extract proprietary files from the matching tablet after source sync:

```bash
cd "$HOME/android/crdroid-onix"
source build/envsetup.sh
breakfast onix
cd device/amazon/onix
adb root
./extract-files.py
```

Then build:

```bash
cd "$HOME/android/crdroid-onix"
source build/envsetup.sh
brunch onix
```

Or run `bash scripts/build-onix.sh` from the Android source root after copying this project directory there or setting `ANDROID_BUILD_TOP`.

## GSI lane

The Doze-off GSI project remains the separate upstream reference:
https://github.com/Doze-off/crdroid_gsi_treble

A generic GSI is not the same thing as an Onyx-targeted ROM. The GSI build still needs a verified Android 17 TrebleDroid source/patch manifest and exact product configuration. The device-specific build lane above must not be described as a GSI.

## Integrated updater

The `src/`, `res/` and `integration/` files are still an updater integration scaffold. They query public GitHub releases but are not yet wired into crDroid Settings, compiled, or allowed to flash a raw system image. The installer backend remains disabled until a safe Onyx recovery/partition update method is implemented and tested.

## Safety and status

- This repository does not contain the multi-gigabyte Android source checkout.
- Amazon proprietary blobs are not redistributed here; extract them from the device.
- Do not use generic logical-partition GSI instructions on this Fire tablet.
- Do not flash any build until it has passed build, recovery, partition-size, boot and hardware validation.
- See [docs/UPSTREAMS.md](docs/UPSTREAMS.md), [device/onyx/README.md](device/onyx/README.md), and [docs/INTEGRATION.md](docs/INTEGRATION.md).

## Validation

Run `bash scripts/validate-project.sh` to validate the local manifest and shell syntax. GitHub Actions runs the same checks on pushes and pull requests. This is project validation, not an Android ROM build.
