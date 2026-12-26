#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "$SCRIPT_DIR/.." && pwd)"
SOURCE_DIR="${1:-$HOME/android/crdroid-onix}"
MANIFEST_URL="https://github.com/crdroidandroid/android.git"
MANIFEST_BRANCH="17.0"
LOCAL_MANIFEST="$PROJECT_ROOT/manifests/onyx.xml"

if ! command -v repo >/dev/null 2>&1; then
  echo "ERROR: Google's repo tool is missing from PATH." >&2
  echo "Install repo: https://gerrit.googlesource.com/git-repo" >&2
  exit 1
fi
if [[ ! -f "$LOCAL_MANIFEST" ]]; then
  echo "ERROR: Onyx local manifest not found: $LOCAL_MANIFEST" >&2
  exit 1
fi
if [[ -e "$SOURCE_DIR/.repo" ]]; then
  echo "ERROR: $SOURCE_DIR already contains a Repo checkout." >&2
  echo "This script will not overwrite or reinitialize an existing tree." >&2
  echo "Copy manifests/onyx.xml to .repo/local_manifests/onyx.xml there, then run repo sync." >&2
  exit 2
fi

mkdir -p "$SOURCE_DIR"
cd "$SOURCE_DIR"
repo init -u "$MANIFEST_URL" -b "$MANIFEST_BRANCH" --git-lfs --no-clone-bundle
mkdir -p .repo/local_manifests
install -m 0644 "$LOCAL_MANIFEST" .repo/local_manifests/onyx.xml

echo "Syncing crDroid 17.0 and the verified Onyx device projects."
repo sync -c --no-clone-bundle --no-tags -j4

cat <<'NEXT'
Source sync complete.

Next, prepare proprietary vendor files from the tablet:
  cd device/amazon/onix
  adb root
  ./extract-files.py

Then build:
  source build/envsetup.sh
  brunch onix

This creates a device-targeted build, not a generic Treble GSI.
Do not flash until the produced package and install path are validated for KFONWI.
NEXT
