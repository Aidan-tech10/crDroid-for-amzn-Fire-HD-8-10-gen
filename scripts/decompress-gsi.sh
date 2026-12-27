#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "Usage: $0 /path/to/verified-image.img.xz|.img.gz" >&2
  exit 2
fi
INPUT="$1"
[[ -f "$INPUT" ]] || { echo "Input file not found: $INPUT" >&2; exit 1; }

case "$INPUT" in
  *.img.xz)
    command -v xz >/dev/null || { echo "xz is required." >&2; exit 1; }
    OUTPUT="${INPUT%.xz}"
    DECOMPRESS=(xz -dc -- "$INPUT")
    ;;
  *.img.gz)
    command -v gzip >/dev/null || { echo "gzip is required." >&2; exit 1; }
    OUTPUT="${INPUT%.gz}"
    DECOMPRESS=(gzip -dc -- "$INPUT")
    ;;
  *)
    echo "Only .img.xz and .img.gz inputs are supported; raw .img is already uncompressed." >&2
    exit 2
    ;;
esac

[[ ! -e "$OUTPUT" ]] || { echo "Refusing to overwrite existing output: $OUTPUT" >&2; exit 1; }
TMP="$OUTPUT.partial"
[[ ! -e "$TMP" ]] || { echo "Temporary output already exists: $TMP" >&2; exit 1; }
cleanup() { rm -f "$TMP"; }
trap cleanup EXIT

echo "Decompressing to a temporary file. The original archive will be preserved."
"${DECOMPRESS[@]}" > "$TMP"
[[ -s "$TMP" ]] || { echo "Decompression produced an empty file." >&2; exit 1; }
mv "$TMP" "$OUTPUT"
trap - EXIT
echo "Created: $OUTPUT"
echo "This only decompresses the image. It does not validate device compatibility or flash anything."
