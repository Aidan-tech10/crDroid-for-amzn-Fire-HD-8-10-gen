#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ANDROID_BUILD_TOP="${ANDROID_BUILD_TOP:-$(pwd)}"
SETTINGS_DIR="$ANDROID_BUILD_TOP/packages/apps/Settings"
PATCH_FILE="$PROJECT_DIR/patches/settings-system-dashboard.patch"

if [[ ! -d "$SETTINGS_DIR" ]]; then
  echo "ERROR: expected crDroid Settings tree at $SETTINGS_DIR" >&2
  echo "Run this from the Android source root or set ANDROID_BUILD_TOP." >&2
  exit 1
fi

if ! grep -q 'android.permission.INTERNET' "$SETTINGS_DIR/AndroidManifest.xml"; then
  echo "ERROR: Settings manifest is missing INTERNET permission; add it before building." >&2
  exit 1
fi

if ! grep -q 'onyx_crdroid_gsi_updater' "$SETTINGS_DIR/res/xml/system_dashboard_fragment.xml"; then
  patch --dry-run -p1 -d "$ANDROID_BUILD_TOP" < "$PATCH_FILE"
fi

mkdir -p "$SETTINGS_DIR/src/com/onyx/updater"
cp "$PROJECT_DIR/src/com/onyx/updater/GitHubGsiReleaseRepository.java" "$SETTINGS_DIR/src/com/onyx/updater/"
cp "$PROJECT_DIR/src/com/onyx/updater/GsiAssetDownloader.java" "$SETTINGS_DIR/src/com/onyx/updater/"
cp "$PROJECT_DIR/src/com/onyx/updater/OnyxSystemUpdaterFragment.java" "$SETTINGS_DIR/src/com/onyx/updater/"

if grep -q 'onyx_crdroid_gsi_updater' "$SETTINGS_DIR/res/xml/system_dashboard_fragment.xml"; then
  echo "Updater preference already exists; source files refreshed."
else
  patch -p1 -d "$ANDROID_BUILD_TOP" < "$PATCH_FILE"
fi

echo "Updater source and Settings > System preference integrated."
echo "Automatic flashing remains disabled by design."
