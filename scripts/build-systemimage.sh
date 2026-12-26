#!/usr/bin/env bash
set -euo pipefail

SOURCE_DIR="${ANDROID_BUILD_TOP:-$PWD}"
: "${TARGET_PRODUCT:?Set TARGET_PRODUCT to the exact verified GSI lunch target first}"
BUILD_VARIANT="${TARGET_BUILD_VARIANT:-userdebug}"
JOBS="${JOBS:-4}"

if [[ ! -f "$SOURCE_DIR/build/envsetup.sh" || ! -d "$SOURCE_DIR/.repo" ]]; then
  echo "ERROR: this is not a synced Android source tree." >&2
  exit 1
fi

cd "$SOURCE_DIR"
# shellcheck disable=SC1091
source build/envsetup.sh
echo "Building the separately configured GSI product: $TARGET_PRODUCT"
lunch "$TARGET_PRODUCT-$BUILD_VARIANT"
m systemimage -j"$JOBS"

OUT_DIR="${OUT_DIR:-$SOURCE_DIR/out/target/product/$TARGET_PRODUCT}"
if [[ ! -f "$OUT_DIR/system.img" ]]; then
  echo "ERROR: expected system.img not found in $OUT_DIR" >&2
  exit 1
fi
echo "Built GSI system image: $OUT_DIR/system.img"
sha256sum "$OUT_DIR/system.img"
echo "This generic GSI is not certified for Onyx and has not been flashed."
