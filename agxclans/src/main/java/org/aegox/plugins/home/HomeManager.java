package org.aegox.plugins.home;

import org.aegox.plugins.core.Main;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor de hogares personales por jugador.
 * Cada jugador puede tener múltiples hogares según su rango/permisos.
 */
public class HomeManager {

    private final Main plugin;
    private final Map<String, Map<String, Location>> playerHomes = new ConcurrentHashMap<>();
    private final Map<String, Integer> maxHomesPerPlayer = new ConcurrentHashMap<>();

    public HomeManager(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Establece el hogar de un jugador.
     * @return true si se estableció correctamente
     */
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
        return true;
    }

    /**
     * Elimina un hogar de un jugador.
     * @return true si se eliminó
     */
    public boolean deleteHome(Player player, String homeName) {
        if (player == null || homeName == null) return false;
        String uuid = player.getUniqueId().toString();
        homeName = homeName.trim().toLowerCase();

        Map<String, Location> homes = playerHomes.get(uuid);
        if (homes == null) return false;

        boolean removed = homes.remove(homeName) != null;
        if (removed) {
            plugin.getLogger().info("Home eliminado: " + player.getName() + " -> " + homeName);
        }
        return removed;
    }

    /**
     * Obtiene la ubicación de un hogar de un jugador.
     * @return Location o null si no existe
     */
    public Location getHome(Player player, String homeName) {
        if (player == null || homeName == null) return null;
        String uuid = player.getUniqueId().toString();
        homeName = homeName.trim().toLowerCase();

        Map<String, Location> homes = playerHomes.get(uuid);
        if (homes == null) return null;

        return homes.get(homeName);
    }

    /**
     * Lista los nombres de hogares de un jugador.
     */
    public List<String> getHomeNames(Player player) {
        if (player == null) return Collections.emptyList();
        Map<String, Location> homes = playerHomes.get(player.getUniqueId().toString());
        if (homes == null) return Collections.emptyList();
        return new ArrayList<>(homes.keySet());
    }

    /**
     * Obtiene el número máximo de hogares permitidos para un jugador.
     * Por defecto 3, se puede ampliar con permisos.
     */
    public int getMaxHomes(Player player) {
        if (player == null) return 1;
        // Permisos para más hogares
        if (player.hasPermission("agxclans.home.unlimited")) return Integer.MAX_VALUE;
        if (player.hasPermission("agxclans.home.vip")) return 10;
        if (player.hasPermission("agxclans.home.vip2")) return 5;
        return 3; // default
    }

    /**
     * Elimina todos los hogares de un jugador (al salir del servidor o borrar cuenta).
     */
    public void removeAllHomes(String playerUuid) {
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
