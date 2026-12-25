package org.aegox.plugins.spawn;

import org.aegox.plugins.core.Main;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Gestor de spawn (punto de aparición) del servidor.
 * Permite establecer un spawn global y spawns por mundo.
 */
public class SpawnManager {

    private final Main plugin;
    private Location globalSpawn;
    private final Map<String, Location> worldSpawns = new HashMap<>();

    public SpawnManager(Main plugin) {
        this.plugin = plugin;
    }

    public void setGlobalSpawn(Location location) {
        this.globalSpawn = location;
        plugin.getLogger().info("Spawn global establecido en " + location.toString());
    }

    public void setSpawn(World world, Location location) {
        worldSpawns.put(world.getName(), location);
        plugin.getLogger().info("Spawn de mundo '" + world.getName() + "' establecido en " + location.toString());
    }

    public Location getSpawn(Player player) {
        if (player == null) return globalSpawn;

        // Primero intentar spawn del mundo actual
        String worldName = player.getWorld().getName();
        if (worldSpawns.containsKey(worldName)) {
            return worldSpawns.get(worldName);
        }

        // Luego spawn global
        if (globalSpawn != null) {
            return globalSpawn;
        }

        // Finalmente, spawn del mundo por defecto del servidor
        return player.getWorld().getSpawnLocation();
    }

    public Location getGlobalSpawn() {
        return globalSpawn;
    }

    public Location getSpawn(World world) {
        return worldSpawns.get(world.getName());
    }

    public void removeSpawn(World world) {
        worldSpawns.remove(world.getName());
    }

    public void removeGlobalSpawn() {
        globalSpawn = null;
    }
}
