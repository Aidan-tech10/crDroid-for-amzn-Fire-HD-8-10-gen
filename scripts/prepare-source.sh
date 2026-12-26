#!/usr/bin/env bash
set -euo pipefail

SOURCE_DIR="${1:-$PWD/crDroid17}"
MANIFEST_URL="https://github.com/crdroidandroid/android.git"
MANIFEST_BRANCH="17.0"

if ! command -v repo >/dev/null 2>&1; then
  echo "ERROR: Google's repo tool is not installed or is not on PATH." >&2
  echo "Install it from https://gerrit.googlesource.com/git-repo" >&2
  exit 1
fi

mkdir -p "$SOURCE_DIR"
cd "$SOURCE_DIR"

if [[ -e .repo ]]; then
  echo "Existing Repo checkout detected at $SOURCE_DIR"
  echo "Not reinitializing it; run 'repo sync' manually after reviewing its manifest."
  exit 2
fi

repo init -u "$MANIFEST_URL" -b "$MANIFEST_BRANCH" --git-lfs --no-clone-bundle

cat <<'NOTICE'
The crDroid 17.0 source manifest is initialized.

Before syncing/building a GSI, add and review a Treble/GSI local manifest
that explicitly supports this Android branch. Do not substitute a Lineage
manifest from another Android release without checking every project revision.
NOTICE

repo sync --current-branch --no-clone-bundle --no-tags -j4
