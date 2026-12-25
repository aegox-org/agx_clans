package org.aegox.plugins.chest.claims;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor de claims de cofres.
 * Soporta configuración individual por clan: clan A puede permitir aliados, clan B no.
 * Protección contra hoppers y pistones.
 */
public class ChestClaimManager {

    private final Main plugin;
    private final Map<Location, ClaimedChest> claimedChests = new ConcurrentHashMap<>();

    public ChestClaimManager(Main plugin) {
        this.plugin = plugin;
    }

    public boolean claimChest(Block block, Team clan) {
        if (!(block.getState() instanceof Chest)) return false;

        Location loc = block.getLocation();

        if (claimedChests.containsKey(loc)) {
            return false; // Ya reclamado
        }

        int maxChests = getMaxChests(clan.getLevel());
        int current = countClaims(clan.getId());

        if (current >= maxChests) {
            return false;
        }

        // Valor por defecto: allowAllies según config del servidor
        boolean allowAllies = plugin.getConfig().getBoolean("allowAllyChests", true);

        ClaimedChest claimed = new ClaimedChest(loc, clan.getId(), allowAllies);
        claimedChests.put(loc, claimed);
        return true;
    }

    public boolean unclaimChest(Block block, Team clan) {
        Location loc = block.getLocation();
        ClaimedChest claimed = claimedChests.get(loc);
        if (claimed == null) return false;
        if (!claimed.getClanId().equals(clan.getId())) return false;
        claimedChests.remove(loc);
        return true;
    }

    public ClaimedChest getClaim(Location location) {
        return claimedChests.get(location);
    }

    public boolean canOpen(Player player, Block block) {
        Location loc = block.getLocation();
        ClaimedChest claimed = claimedChests.get(loc);
        if (claimed == null) return true; // No reclamado, cualquiera puede abrir

        Team clan = plugin.getTeamManager().getTeam(claimed.getClanId());
        if (clan == null) return true;

        // Miembro del clan propietario
        if (clan.isMember(player.getUniqueId())) return true;

        // Aliados: solo si el clan propietario lo permite
        org.aegox.plugins.team.domain.Team playerTeam = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (claimed.isAllowAllies() && playerTeam != null && clan.isAlly(playerTeam.getId())) {
            return true;
        }

        return false;
    }

    public int countClaims(UUID clanId) {
        int count = 0;
        for (ClaimedChest c : claimedChests.values()) {
            if (c.getClanId().equals(clanId)) count++;
        }
        return count;
    }

    public int getMaxChests(int level) {
        if (level <= 10) return 2;
        if (level <= 25) return 4;
        if (level <= 50) return 8;
        return 16;
    }

    public Collection<ClaimedChest> getAllClaims() {
        return Collections.unmodifiableCollection(claimedChests.values());
    }
}
