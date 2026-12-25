package org.aegox.plugins.warp.system;

import org.bukkit.Location;

import java.util.UUID;

/**
 * Representa un warp de clan.
 * Puede ser privado (solo miembros del clan) o público (cualquier jugador).
 */
public class Warp {

    private final String name;
    private final UUID clanId;
    private final Location location;
    private final String password; // null si es público
    private final boolean isPublic;
    private final long createdAt;

    public Warp(String name, UUID clanId, Location location, String password, boolean isPublic) {
        this.name = name;
        this.clanId = clanId;
        this.location = location;
        this.password = password;
        this.isPublic = isPublic;
        this.createdAt = System.currentTimeMillis();
    }

    public String getName() {
        return name;
    }

    public UUID getClanId() {
        return clanId;
    }

    public Location getLocation() {
        return location;
    }

    public String getPassword() {
        return password;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public boolean hasPassword() {
        return password != null && !password.isEmpty();
    }

    public boolean checkPassword(String input) {
        if (!hasPassword()) return true;
        return password.equals(input);
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
