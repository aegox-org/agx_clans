package org.aegox.plugins.claims;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor de claims (reclamaciones de terreno) de equipos.
 * Permite reclamar áreas del mundo para equipos, con soporte para sub-claims de miembros.
 */
public class ClaimManager {

    private final Main plugin;
    private final Map<String, Claim> claimsById = new ConcurrentHashMap<>();
    private final Map<String, List<Claim>> claimsByClan = new ConcurrentHashMap<>(); // clanId -> lista de claims
    private final Map<String, Map<String, Claim>> claimsByLocation = new ConcurrentHashMap<>(); // "world:x,z" -> claim

    public ClaimManager(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Crea un claim para un equipo.
     */
    public boolean claimArea(String clanId, String ownerUuid, Location min, Location max, boolean subClaim) {
        String worldName = min.getWorld().getName();
        int minX = Math.min(min.getBlockX(), max.getBlockX());
        int minY = Math.min(min.getBlockY(), max.getBlockY());
        int minZ = Math.min(min.getBlockZ(), max.getBlockZ());
        int maxX = Math.max(min.getBlockX(), max.getBlockX());
        int maxY = Math.max(min.getBlockY(), max.getBlockY());
        int maxZ = Math.max(min.getBlockZ(), max.getBlockZ());

        // Verificar solapamiento con claims existentes
        for (Claim existing : claimsByClan.getOrDefault(clanId, Collections.emptyList())) {
            if (overlaps(existing, minX, minY, minZ, maxX, maxY, maxZ, worldName)) {
                return false; // Ya hay un claim aquí
            }
        }

        String id = UUID.randomUUID().toString();
        Claim claim = new Claim(id, clanId, ownerUuid, min, max, subClaim);
        claimsById.put(id, claim);

        claimsByClan.computeIfAbsent(clanId, k -> new ArrayList<>()).add(claim);

        // Indexar por ubicación para búsqueda rápida
        String locKey = worldName + ":" + minX + ":" + minZ;
        claimsByLocation.computeIfAbsent(locKey, k -> new ConcurrentHashMap<>()).put(id, claim);

        plugin.getLogger().info("Claim creado: " + claim.getId() + " para clan " + clanId);
        return true;
    }

    /**
     * Elimina un claim por ID.
     */
    public boolean unclaim(String claimId) {
        Claim claim = claimsById.get(claimId);
        if (claim == null) return false;

        claimsById.remove(claimId);
        claimsByClan.get(claim.getClanId()).remove(claim);

        String locKey = claim.getWorldName() + ":" + claim.getMinX() + ":" + claim.getMinZ();
        Map<String, Claim> locMap = claimsByLocation.get(locKey);
        if (locMap != null) {
            locMap.remove(claimId);
            if (locMap.isEmpty()) claimsByLocation.remove(locKey);
        }

        return true;
    }

    /**
     * Obtiene el claim en una ubicación específica.
     */
    public Claim getClaimAt(Location location) {
        String locKey = location.getWorld().getName() + ":" + location.getBlockX() + ":" + location.getBlockZ();
        Map<String, Claim> locMap = claimsByLocation.get(locKey);
        if (locMap == null) return null;

        for (Claim claim : locMap.values()) {
            if (claim.contains(location)) {
                return claim;
            }
        }
        return null;
    }

    /**
     * Obtiene todos los claims de un clan.
     */
    public List<Claim> getClaimsByClan(String clanId) {
        return claimsByClan.getOrDefault(clanId, Collections.emptyList());
    }

    /**
     * Elimina todos los claims de un equipo (al disolverse el equipo).
     */
    public void removeAllClaimsForClan(String clanId) {
        List<Claim> claims = claimsByClan.get(clanId);
        if (claims == null) return;

        for (Claim claim : claims) {
            claimsById.remove(claim.getId());
            String locKey = claim.getWorldName() + ":" + claim.getMinX() + ":" + claim.getMinZ();
            Map<String, Claim> locMap = claimsByLocation.get(locKey);
            if (locMap != null) {
                locMap.remove(claim.getId());
                if (locMap.isEmpty()) claimsByLocation.remove(locKey);
            }
        }
        claimsByClan.remove(clanId);
    }

    /**
     * Verifica si un jugador puede construir/interactuar en una ubicación.
     * Retorna true si puede, false si está protegido.
     */
    public boolean canBuild(Player player, Location location) {
        if (player == null || location == null) return false;

        Claim claim = getClaimAt(location);
        if (claim == null) return true; // No está reclamado, se puede construir

        String clanId = claim.getClanId();
        String playerUuid = player.getUniqueId().toString();

        // El owner del claim puede construir siempre
        if (claim.getOwnerUuid().equals(playerUuid)) return true;

        // Si es sub-claim, solo el owner del sub-claim y el owner del equipo pueden construir
        if (claim.isSubClaim()) {
            return claim.getOwnerUuid().equals(playerUuid) || isTeamOwner(clanId, playerUuid);
        }

        // Si es claim del equipo, solo owners del equipo pueden construir (no miembros regulares)
        return isTeamOwner(clanId, playerUuid);
    }

    /**
     * Verifica si un jugador es owner del equipo.
     */
    private boolean isTeamOwner(String clanId, String playerUuid) {
        // Aquí deberíamos consultar al TeamManager, pero para evitar dependencia circular,
        // usamos un método auxiliar que el Main puede proporcionar
        return plugin.getTeamManager() != null &&
               plugin.getTeamManager().getPlayerTeam(UUID.fromString(playerUuid)) != null &&
               plugin.getTeamManager().getPlayerTeam(UUID.fromString(playerUuid)).getId().equals(clanId) &&
               plugin.getTeamManager().getPlayerTeam(UUID.fromString(playerUuid)).getOwnerUuid().equals(playerUuid);
    }

    /**
     * Obtiene el team owner UUID (método auxiliar).
     * Nota: Esto requiere que TeamManager tenga getOwnerUuid o similar.
     */
    public boolean isOwnerOfTeam(UUID playerUuid, String teamId) {
        return plugin.getTeamManager().getPlayerTeam(playerUuid) != null &&
               plugin.getTeamManager().getPlayerTeam(playerUuid).getId().equals(teamId) &&
               plugin.getTeamManager().getPlayerTeam(playerUuid).getOwnerUuid().equals(playerUuid);
    }
}
