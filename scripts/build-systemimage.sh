#!/usr/bin/env bash
set -euo pipefail

SOURCE_DIR="${ANDROID_BUILD_TOP:-$PWD}"
: "${TARGET_PRODUCT:?Set TARGET_PRODUCT to the exact verified ARM64 GSI lunch target first}"
BUILD_VARIANT="${TARGET_BUILD_VARIANT:-userdebug}"
JOBS="${JOBS:-4}"

if [[ ! -f "$SOURCE_DIR/build/envsetup.sh" ]]; then
  echo "ERROR: $SOURCE_DIR is not an Android source root (build/envsetup.sh missing)." >&2
  exit 1
fi

if [[ ! -d "$SOURCE_DIR/.repo" ]]; then
  echo "ERROR: Android Repo checkout metadata is missing." >&2
  exit 1
fi

cd "$SOURCE_DIR"
# shellcheck disable=SC1091
source build/envsetup.sh

echo "Building systemimage for product: $TARGET_PRODUCT ($BUILD_VARIANT)"
echo "This does not flash or install anything."
lunch "$TARGET_PRODUCT-$BUILD_VARIANT"
m systemimage -j"$JOBS"

OUT_DIR="${OUT_DIR:-$SOURCE_DIR/out/target/product/$TARGET_PRODUCT}"
if [[ ! -f "$OUT_DIR/system.img" ]]; then
  echo "ERROR: build finished without the expected $OUT_DIR/system.img" >&2
  exit 1
fi

echo "Built image: $OUT_DIR/system.img"
sha256sum "$OUT_DIR/system.img"
