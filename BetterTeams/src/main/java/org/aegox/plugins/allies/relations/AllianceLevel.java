package org.aegox.plugins.allies.relations;

/**
 * Niveles de alianza entre clanes.
 * lv1 = Alianza básica
 * lv2 = Alianza avanzada (ayuda en guerra, etc)
 */
public enum AllianceLevel {
    NONE(0, "Ninguna", false, false),
    BASIC(1, "Alianza Básica", true, false),
    ADVANCED(2, "Alianza Avanzada", true, true);

    private final int level;
    private final String label;
    private final boolean shareChat;
    private final boolean warAssist;

    AllianceLevel(int level, String label, boolean shareChat, boolean warAssist) {
        this.level = level;
        this.label = label;
        this.shareChat = shareChat;
        this.warAssist = warAssist;
    }

    public int getLevel() {
        return level;
    }

    public String getLabel() {
        return label;
    }

    public boolean isShareChat() {
        return shareChat;
    }

    public boolean isWarAssist() {
        return warAssist;
    }

    public static AllianceLevel fromInt(int level) {
        for (AllianceLevel al : values()) {
            if (al.level == level) return al;
        }
        return NONE;
    }
}
