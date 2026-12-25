package org.aegox.plugins.chest.claims;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;

import java.util.*;

/**
 * Reclamación de cofres físicos por equipo.
 * Los aliados pueden abrir si allowAllyChests está activo.
 */
public class ChestClaim {

    private final Main plugin;
    private final Map<Location, Team> claimedChests = new HashMap<>();

    public ChestClaim(Main plugin) {
        this.plugin = plugin;
    }

    public boolean claimChest(Block block, Team team) {
        if (!(block.getState() instanceof Chest)) return false;
        Location loc = block.getLocation();

        if (claimedChests.containsKey(loc)) {
            return false; // Ya reclamado
        }

        int maxChests = team.getMemberLimit(); // Simplificado
        int current = countClaims(team);
        if (current >= maxChests) {
            return false;
        }

        claimedChests.put(loc, team);
        return true;
    }

    public boolean unclaimChest(Block block, Team team) {
        Location loc = block.getLocation();
        Team owner = claimedChests.get(loc);
        if (owner != null && owner.equals(team)) {
            claimedChests.remove(loc);
            return true;
        }
        return false;
    }

    public Team getClaimingTeam(Location location) {
        return claimedChests.get(location);
    }

    public boolean canOpen(Player player, Block block) {
        // Placeholder: verificar si el jugador puede abrir el cofre
        return true;
    }

    private int countClaims(Team team) {
        int count = 0;
        for (Team t : claimedChests.values()) {
            if (t.equals(team)) count++;
        }
        return count;
    }
}
