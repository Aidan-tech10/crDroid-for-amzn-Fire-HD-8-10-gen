package com.onyx.updater;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Interprets common Treble GSI filename tokens; this is a warning aid, not a compatibility proof. */
public final class GsiAssetCompatibility {
    public enum PartitionLayout { A_ONLY, A_B, UNKNOWN }
    public enum Flavor { GAPPS, MICROG, VANILLA, UNKNOWN }

    private static final Pattern ARM64_LAYOUT = Pattern.compile(
            "(?i)(?:^|[_-])arm64(?:[_-][a-z0-9]+)?[_-](ab|a)(?=[_.-]|$)");

    private GsiAssetCompatibility() {}

    public static PartitionLayout partitionLayout(String filename) {
        if (filename == null) return PartitionLayout.UNKNOWN;
        Matcher m = ARM64_LAYOUT.matcher(filename);
        if (!m.find()) return PartitionLayout.UNKNOWN;
        return "ab".equalsIgnoreCase(m.group(1))
                ? PartitionLayout.A_B : PartitionLayout.A_ONLY;
    }

    public static boolean isArm64(String filename) {
        return filename != null && filename.toLowerCase(Locale.ROOT).contains("arm64");
    }

    public static Flavor flavor(String filename) {
        if (filename == null) return Flavor.UNKNOWN;
        String n = filename.toUpperCase(Locale.ROOT);
        if (n.contains("GAPPS")) return Flavor.GAPPS;
        if (n.contains("MICROG")) return Flavor.MICROG;
        if (n.contains("VANILLA")) return Flavor.VANILLA;
        return Flavor.UNKNOWN;
    }

    public static String flavorLabel(String filename) {
        switch (flavor(filename)) {
            case GAPPS: return "Google apps";
            case MICROG: return "microG";
            case VANILLA: return "Vanilla";
            default: return "Flavor unspecified";
        }
    }

    public static String layoutLabel(String filename) {
        switch (partitionLayout(filename)) {
            case A_ONLY: return "A-only";
            case A_B: return "A/B";
            default: return "Partition layout unknown";
        }
    }

    /** Onix/KFONWI uses a legacy A-only partition map; A/B assets must not be flashed to it. */
    public static String onixAssessment(String filename) {
        if (!isArm64(filename)) return "Not identified as ARM64; not a candidate for Onix.";
        switch (partitionLayout(filename)) {
            case A_B:
                return "NOT A MATCH: this is an A/B GSI, while Onix/KFONWI uses an A-only partition layout.";
            case A_ONLY:
                return "PARTITION-LAYOUT CANDIDATE ONLY: ARM64 A-only matches the broad layout, but this image is not certified or tested on Onix.";
            default:
                return "UNKNOWN: the filename does not identify a supported A-only variant. Do not flash.";
        }
    }

    public static boolean isOnixLayoutCandidate(String filename) {
        return isArm64(filename) && partitionLayout(filename) == PartitionLayout.A_ONLY;
    }

    public static String compressionLabel(String filename) {
        if (filename == null) return "Unknown format";
        String n = filename.toLowerCase(Locale.ROOT);
        if (n.endsWith(".img.xz")) return "XZ-compressed image";
        if (n.endsWith(".img.gz")) return "Gzip-compressed image";
        if (n.endsWith(".img")) return "Uncompressed image";
        return "Unknown format";
    }
}
