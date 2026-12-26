# Onyx vendor files

This directory intentionally contains no proprietary binaries yet.

A device-specific vendor package must be extracted from a legally obtained, exact-model Fire HD 8 10th Gen (KFONWI / onyx) firmware image or a verified working installation. Do not copy blobs from other Fire generations, Fire HD 8 Plus, or unrelated MediaTek devices.

Before adding binaries, record:
- Source firmware version and build fingerprint.
- Extraction method and source image checksums.
- License/provenance notes for each imported component.
- Required symlinks, permissions and SELinux labels.
- Whether the blob is compatible with Android 17's required interfaces.

A GSI normally reuses the device's existing vendor partition; this project must not silently replace it.
