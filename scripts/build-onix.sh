#!/usr/bin/env bash
set -euo pipefail
SOURCE_DIR="${ANDROID_BUILD_TOP:-$PWD}"
if [[ ! -f "$SOURCE_DIR/build/envsetup.sh" || ! -d "$SOURCE_DIR/.repo" ]]; then
  echo "ERROR: run this from a synced crDroid Android source tree." >&2
  exit 1
fi
cd "$SOURCE_DIR"
# shellcheck disable=SC1091
source build/envsetup.sh
echo "Preparing the Onyx device target..."
breakfast onix
if [[ ! -f device/amazon/onix/lineage_onix.mk ]]; then
  echo "ERROR: upstream Onix product makefile is missing." >&2
  exit 1
fi
if [[ ! -f vendor/amazon/onix/BoardConfigVendor.mk ]]; then
  echo "ERROR: proprietary vendor files are missing." >&2
  echo "On a rooted matching device, run: cd device/amazon/onix && ./extract-files.py" >&2
  exit 2
fi
echo "Building crDroid for Amazon Fire HD 8 10th Gen (onix / KFONWI)..."
brunch onix
OUT_DIR="${OUT:-$SOURCE_DIR/out/target/product/onix}"
echo "Build output directory: $OUT_DIR"
find "$OUT_DIR" -maxdepth 1 -type f \( -name '*.zip' -o -name '*.img' \) -print 2>/dev/null || true
