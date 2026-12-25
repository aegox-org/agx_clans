package org.aegox.plugins.team.domain;

/**
 * Estado de relación entre dos equipos.
 * Soporta ALLY, NEUTRAL y ENEMY (guerra).
 */
public enum WarState {
    ALLY("Aliado"),
    NEUTRAL("Neutral"),
    ENEMY("En Guerra");

    private final String label;

    WarState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isHostile() {
        return this == ENEMY;
    }

    public boolean isFriendly() {
        return this == ALLY;
    }
}
