#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "$SCRIPT_DIR/.." && pwd)"
SOURCE_DIR="${1:-$HOME/android/crdroid-onix}"
MANIFEST_URL="https://github.com/crdroidandroid/android.git"
MANIFEST_BRANCH="17.0"
SYNC_JOBS="${SYNC_JOBS:-2}"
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

mkdir -p "$SOURCE_DIR"
cd "$SOURCE_DIR"
if [[ ! -d .repo ]]; then
  echo "Initializing crDroid Android 17.0 source..."
  repo init -u "$MANIFEST_URL" -b "$MANIFEST_BRANCH" --git-lfs --no-clone-bundle
elif [[ ! -f .repo/manifest.xml ]]; then
  echo "ERROR: $SOURCE_DIR has a .repo directory but no .repo/manifest.xml." >&2
  echo "This does not look like a completed Repo initialization; inspect it before continuing." >&2
  exit 2
else
  echo "Reusing existing Repo checkout; not reinitializing or deleting source data."
  echo "Expected manifest: $MANIFEST_URL, branch $MANIFEST_BRANCH."
fi

mkdir -p .repo/local_manifests
install -m 0644 "$LOCAL_MANIFEST" .repo/local_manifests/onyx.xml

echo "Syncing crDroid 17.0 and the pinned Onyx device projects."
echo "This resumes an interrupted sync and preserves already-downloaded projects."
repo sync -c --no-clone-bundle --no-tags -j"$SYNC_JOBS"

cat <<'NEXT'
Source sync complete.

Next, prepare proprietary vendor files from the tablet:
  source build/envsetup.sh
  breakfast onix
  cd device/amazon/onix
  adb root
  ./extract-files.py

Then build:
  cd to the Android source root
  source build/envsetup.sh
  brunch onix

This creates a device-targeted build, not a generic Treble GSI.
Do not flash until the produced package and install path are validated for KFONWI.
NEXT
