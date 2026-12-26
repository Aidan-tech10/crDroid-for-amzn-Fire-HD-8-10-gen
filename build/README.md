# Android 17 build targets

This project now tracks two separate Android build paths. Do not mix their artifacts or install procedures.

## A. Device-targeted Onyx crDroid port

The primary path uses crDroid's Android 17 source manifest and the exact Onyx hardware dependencies in `manifests/onyx.xml`. The device source codename is `onix` and the supported retail model is KFONWI.

From a Linux x86-64 build host with Android build dependencies and Google's `repo` tool:

```bash
bash scripts/prepare-source.sh "$HOME/android/crdroid-onix"
cd "$HOME/android/crdroid-onix"
source build/envsetup.sh
breakfast onix
```

Extract proprietary blobs from the matching tablet running a compatible Android 17 build:

```bash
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

The device tree is upstream LineageOS 24.0 hardware configuration. It is an Android 17 starting point for a crDroid port, not proof that a crDroid build boots or that every hardware feature works. A successful clean build and real device testing are still required.

## B. Generic Treble GSI

The requested upstream GSI project is https://github.com/Doze-off/crdroid_gsi_treble. A generic GSI is not an Onyx-targeted ROM.

The repository's `scripts/build-systemimage.sh` is only a generic helper for a separately prepared and verified GSI source tree/product. This repository does not yet contain the required pinned Android 17 TrebleDroid local manifest and product configuration, so this path is not currently a reproducible build.

## Build host requirements

Use a Linux x86-64 machine, a case-sensitive filesystem, sufficient RAM, and hundreds of gigabytes of free SSD space. The official Onix build guide specifies at least 64 GB RAM and 400 GB storage for recent LineageOS branches. Do not attempt a full Android 17 build on the Fire tablet or assume a 16 GB laptop is adequate.

## Safety

Neither path authorizes flashing. Verify package contents, partition sizes, recovery restore, and device compatibility before installation. The tablet has been observed to lack dynamic partitions; do not copy generic logical-partition GSI instructions onto KFONWI.
