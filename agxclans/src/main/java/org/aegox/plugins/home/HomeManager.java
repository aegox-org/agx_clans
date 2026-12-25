package org.aegox.plugins.home;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class HomeManager {

    private final Main plugin;
    private final Map<UUID, Map<String, Location>> playerHomes = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> maxHomesPerPlayer = new ConcurrentHashMap<>();

    public HomeManager(Main plugin) {
        this.plugin = plugin;
    }

    public boolean setHome(Player player, String homeName) {
        if (player == null || homeName == null || homeName.trim().isEmpty()) return false;

        String uuid = player.getUniqueId().toString();
        homeName = homeName.trim().toLowerCase();

        int maxHomes = getMaxHomes(player);
        Map<String, Location> homes = playerHomes.computeIfAbsent(uuid, k -> new HashMap<>());

        if (!homes.containsKey(homeName) && homes.size() >= maxHomes) {
            player.sendMessage("§cHas alcanzado el límite de hogares (" + maxHomes + ").");
            return false;
        }

        homes.put(homeName, player.getLocation());
        plugin.getLogger().info("Home establecido: " + player.getName() + " -> " + homeName + " @ " + player.getLocation().toString());
        player.sendMessage("§aHogar establecido: §b" + homeName);
        return true;
    }

    public boolean deleteHome(Player player, String homeName) {
        if (player == null || homeName == null) return false;
        String uuid = player.getUniqueId().toString();
        homeName = homeName.trim().toLowerCase();

        Map<String, Location> homes = playerHomes.get(uuid);
        if (homes == null) return false;

        boolean removed = homes.remove(homeName) != null;
        if (removed) {
            plugin.getLogger().info("Home eliminado: " + player.getName() + " -> " + homeName);
            player.sendMessage("§aHogar eliminado: §b" + homeName);
        }
        return removed;
    }

    public Location getHome(Player player, String homeName) {
        if (player == null || homeName == null) return null;
        String uuid = player.getUniqueId().toString();
        homeName = homeName.trim().toLowerCase();

        Map<String, Location> homes = playerHomes.get(uuid);
        if (homes == null) return null;

        return homes.get(homeName);
    }

    public List<String> getHomeNames(Player player) {
        if (player == null) return Collections.emptyList();
        Map<String, Location> homes = playerHomes.get(player.getUniqueId().toString());
        if (homes == null) return Collections.emptyList();
        return new ArrayList<>(homes.keySet());
    }

    public int getMaxHomes(Player player) {
        if (player == null) return 1;
        if (player.hasPermission("agxclans.home.unlimited")) return Integer.MAX_VALUE;
        if (player.hasPermission("agxclans.home.vip")) return 10;
        if (player.hasPermission("agxclans.home.vip2")) return 5;
        return 3;
    }

    public void removeAllHomes(UUID playerUuid) {
        playerHomes.remove(playerUuid);
    }

    public int getTotalHomes() {
        int count = 0;
        for (Map<String, Location> homes : playerHomes.values()) {
            count += homes.size();
        }
        return count;
    }
}
