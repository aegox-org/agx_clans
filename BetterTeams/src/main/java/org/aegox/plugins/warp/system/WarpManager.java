package org.aegox.plugins.warp.system;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor de warps de clan.
 * Límites por nivel, contraseñas opcionales, warp público o privado.
 */
public class WarpManager {

    private final Main plugin;
    private final Map<String, Warp> warps = new ConcurrentHashMap<>();

    public WarpManager(Main plugin) {
        this.plugin = plugin;
    }

    public boolean setWarp(String name, Team clan, Location location, String password, boolean isPublic) {
        int maxWarps = getMaxWarps(clan.getLevel());
        int current = countWarps(clan.getId());

        if (current >= maxWarps) {
            return false;
        }

        if (warps.containsKey(name.toLowerCase())) {
            return false; // Ya existe un warp con ese nombre
        }

        Warp warp = new Warp(name, clan.getId(), location, password, isPublic);
        warps.put(name.toLowerCase(), warp);
        return true;
    }

    public boolean removeWarp(String name, Team clan) {
        Warp warp = warps.get(name.toLowerCase());
        if (warp == null) return false;
        if (!warp.getClanId().equals(clan.getId())) return false;
        warps.remove(name.toLowerCase());
        return true;
    }

    public Warp getWarp(String name) {
        return warps.get(name.toLowerCase());
    }

    public boolean canUseWarp(Player player, Warp warp) {
        if (warp.isPublic()) return true;
        Team clan = plugin.getTeamManager().getTeam(warp.getClanId());
        if (clan != null && clan.isMember(player.getUniqueId())) return true;
        return false;
    }

    public List<Warp> getWarpsByClan(UUID clanId) {
        List<Warp> result = new ArrayList<>();
        for (Warp warp : warps.values()) {
            if (warp.getClanId().equals(clanId)) {
                result.add(warp);
            }
        }
        return result;
    }

    public int getMaxWarps(int level) {
        // Límites escalonados por nivel
        if (level <= 10) return 2;
        if (level <= 25) return 4;
        if (level <= 50) return 8;
        return 16;
    }

    private int countWarps(UUID clanId) {
        int count = 0;
        for (Warp warp : warps.values()) {
            if (warp.getClanId().equals(clanId)) count++;
        }
        return count;
    }
}
