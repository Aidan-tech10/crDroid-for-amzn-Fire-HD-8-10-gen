#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
python3 - "$ROOT/manifests/onyx.xml" <<'PY'
import re, sys
import xml.etree.ElementTree as ET
root = ET.parse(sys.argv[1]).getroot()
assert root.tag == "manifest", "local manifest root must be <manifest>"
projects = root.findall("project")
assert len(projects) == 6, f"expected 6 Onyx projects, got {len(projects)}"
paths = [p.attrib["path"] for p in projects]
assert len(paths) == len(set(paths)), "duplicate project path"
for p in projects:
    assert p.attrib.get("remote") == "github", p.attrib
    assert p.attrib.get("name", "").startswith("LineageOS/"), p.attrib
    assert re.fullmatch(r"[0-9a-f]{40}", p.attrib.get("revision", "")), p.attrib
print(f"Validated {len(projects)} Onyx projects with immutable commit revisions.")
PY
bash -n "$ROOT/scripts/prepare-source.sh"
bash -n "$ROOT/scripts/build-onix.sh"
bash -n "$ROOT/scripts/build-systemimage.sh"
bash -n "$ROOT/scripts/integrate-updater-settings.sh"
bash -n "$ROOT/scripts/decompress-gsi.sh"
python3 "$ROOT/scripts/test-updater-contract.py" "$ROOT"
git apply --stat "$ROOT/patches/settings-system-dashboard.patch" >/dev/null
echo "Shell syntax, updater contract, and Settings patch-format checks passed."
