package org.aegox.plugins.team.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Rol de un jugador dentro de un equipo/clan.
 * Definido dinámicamente en roles.yml por cada servidor.
 */
public class TeamRole {

    public enum RoleColor {
        DEFAULT, GOLD, RED, GREEN, BLUE, YELLOW, AQUA, LIGHT_PURPLE, WHITE, GRAY
    }

    private final String id;
    private final String displayName;
    private final int hierarchy; // mayor = más autoridad
    private final Set<String> permissions = new HashSet<>();
    private final RoleColor color;

    public TeamRole(String id, String displayName, int hierarchy, RoleColor color) {
        this.id = id;
        this.displayName = displayName;
        this.hierarchy = hierarchy;
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getHierarchy() {
        return hierarchy;
    }

    public Set<String> getPermissions() {
        return permissions;
    }

    public void addPermission(String permission) {
        permissions.add(permission);
    }

    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }

    public RoleColor getColor() {
        return color;
    }
}
