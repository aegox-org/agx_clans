package org.aegox.plugins.util;

/**
 * Compatibilidad de versiones de Minecraft: 1.19.x, 1.20.x, 1.21.x y 26.x.x.
 */
public class VersionCompat {

    public enum VersionSeries {
        V1_19("1.19.x"),
        V1_20("1.20.x"),
        V1_21("1.21.x"),
        V26("26.x.x"),
        UNKNOWN("unknown");

        private final String label;

        VersionSeries(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public static VersionSeries detectVersion(String serverVersion) {
        if (serverVersion == null) return VersionSeries.UNKNOWN;
        if (serverVersion.contains("26")) return VersionSeries.V26;
        if (serverVersion.contains("1.21")) return VersionSeries.V1_21;
        if (serverVersion.contains("1.20")) return VersionSeries.V1_20;
        if (serverVersion.contains("1.19")) return VersionSeries.V1_19;
        return VersionSeries.UNKNOWN;
    }
}
