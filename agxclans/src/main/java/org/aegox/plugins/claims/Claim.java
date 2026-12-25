package org.aegox.plugins.claims;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.UUID;

/**
 * Representa un claim (reclamo de terreno) de un equipo.
 * Puede ser un claim principal (owner del equipo) o un sub-claim (miembro del equipo).
 */
public class Claim {

    private final String id;
    private final String clanId;
    private final String ownerUuid; // UUID del jugador que reclamó (puede ser owner o miembro)
    private final String worldName;
    private final int minX, minY, minZ;
    private final int maxX, maxY, maxZ;
    private final boolean subClaim; // true si es un sub-claim de un miembro
    private final long createdAt;

    public Claim(String id, String clanId, String ownerUuid, Location min, Location max, boolean subClaim) {
        this.id = id;
        this.clanId = clanId;
        this.ownerUuid = ownerUuid;
        this.worldName = min.getWorld().getName();
        this.minX = Math.min(min.getBlockX(), max.getBlockX());
        this.minY = Math.min(min.getBlockY(), max.getBlockY());
        this.minZ = Math.min(min.getBlockZ(), max.getBlockZ());
        this.maxX = Math.max(min.getBlockX(), max.getBlockX());
        this.maxY = Math.max(min.getBlockY(), max.getBlockY());
        this.maxZ = Math.max(min.getBlockZ(), max.getBlockZ());
        this.subClaim = subClaim;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public String getClanId() { return clanId; }
    public String getOwnerUuid() { return ownerUuid; }
    public String getWorldName() { return worldName; }
    public int getMinX() { return minX; }
    public int getMinY() { return minY; }
    public int getMinZ() { return minZ; }
    public int getMaxX() { return maxX; }
    public int getMaxY() { return maxY; }
    public int getMaxZ() { return maxZ; }
    public boolean isSubClaim() { return subClaim; }
    public long getCreatedAt() { return createdAt; }

    /**
     * Verifica si una ubicación está dentro de este claim.
     */
    public boolean contains(Location loc) {
        if (!loc.getWorld().getName().equals(worldName)) return false;
        return loc.getBlockX() >= minX && loc.getBlockX() <= maxX
            && loc.getBlockY() >= minY && loc.getBlockY() <= maxY
            && loc.getBlockZ() >= minZ && loc.getBlockZ() <= maxZ;
    }

    /**
     * Verifica si un bloque está dentro de este claim.
     */
    public boolean contains(int x, int y, int z, String worldName) {
        if (!this.worldName.equals(worldName)) return false;
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public int getArea() {
        return (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
    }

    @Override
    public String toString() {
        return "Claim{id='" + id + "', clan='" + clanId + "', owner='" + ownerUuid + "', world='" + worldName + "', subClaim=" + subClaim + "}";
    }
}
