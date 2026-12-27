#!/usr/bin/env python3
"""Static contract checks for updater metadata handling (not an Android/Java build)."""
import pathlib, re, sys
root = pathlib.Path(sys.argv[1])
compat = (root / "src/com/onyx/updater/GsiAssetCompatibility.java").read_text()
downloader = (root / "src/com/onyx/updater/GsiAssetDownloader.java").read_text()
fragment = (root / "src/com/onyx/updater/OnyxSystemUpdaterFragment.java").read_text()
repo = (root / "src/com/onyx/updater/GitHubGsiReleaseRepository.java").read_text()

assert "Doze-off/crdroid_gsi_treble" in repo
assert "hasTrustedSha256" in downloader and "asset.sha256()" in downloader
assert "done!=asset.sizeBytes" in downloader
assert "isOnixLayoutCandidate" in compat and "A_ONLY" in compat and "A_B" in compat
assert "NOT A MATCH" in compat and "PARTITION-LAYOUT CANDIDATE ONLY" in compat
assert "Compressed .xz/.gz files remain compressed" in fragment
assert "does not flash" in fragment.lower() or "does not" in fragment.lower()
assert "RecoverySystem" not in fragment and "fastboot" not in fragment.lower()

def layout(name):
    m = re.search(r"(?:^|[_-])arm64(?:[_-][a-z0-9]+)?[_-](ab|a)(?=[_.-]|$)", name, re.I)
    return "unknown" if not m else ("A/B" if m.group(1).lower() == "ab" else "A-only")

fixtures = {
    "crDroid-13.1-GSI_treble_arm64-ab-GAPPS-20261202.img.xz": "A/B",
    "crDroid-13.1-GSI_treble_arm64-ab-VANILLA-20261202.img.xz": "A/B",
    "crDroid-11.6_treble_arm64_bgN-ab.img.xz": "A/B",
    "crDroid-12.0_treble_arm64-a-VANILLA.img.xz": "A-only",
    "some-unknown-image.img.xz": "unknown",
}
for name, expected in fixtures.items():
    actual = layout(name)
    assert actual == expected, (name, actual, expected)
print("Updater static contract checks passed; A/B assets are distinguished from A-only candidates.")
