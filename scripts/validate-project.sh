#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
python3 - "$ROOT/manifests/onyx.xml" <<'PY'
import sys
import xml.etree.ElementTree as ET
root = ET.parse(sys.argv[1]).getroot()
assert root.tag == "manifest", "local manifest root must be <manifest>"
projects = root.findall("project")
assert len(projects) == 6, f"expected 6 Onyx projects, got {len(projects)}"
paths = [p.attrib["path"] for p in projects]
assert len(paths) == len(set(paths)), "duplicate project path"
for p in projects:
    assert p.attrib.get("name", "").startswith("LineageOS/"), p.attrib
    assert p.attrib.get("revision") == "refs/heads/lineage-24.0", p.attrib
print(f"Validated {len(projects)} Onyx project entries.")
PY
bash -n "$ROOT/scripts/prepare-source.sh"
bash -n "$ROOT/scripts/build-onix.sh"
bash -n "$ROOT/scripts/build-systemimage.sh"
echo "Shell syntax checks passed."
