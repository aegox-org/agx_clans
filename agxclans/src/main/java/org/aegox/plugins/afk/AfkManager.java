package org.aegox.plugins.afk;

import org.aegox.plugins.core.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Sistema AFK (Away From Keyboard).
 * Detecta inactividad y marca a los jugadores como AFK automáticamente.
 */
public class AfkManager implements org.bukkit.event.Listener {

    private final Main plugin;
    private final Map<UUID, Long> lastActivity = new java.util.HashMap<>();
    private final Map<UUID, Boolean> isAfk = new java.util.HashMap<>();
    private final Map<UUID, String> afkReason = new java.util.HashMap<>();

    private int afkTimeoutMinutes = 5;

    public AfkManager(Main plugin) {
        this.plugin = plugin;
        this.afkTimeoutMinutes = plugin.getConfig().getInt("afk.timeoutMinutes", 5);

        // Programar tarea periódica para verificar AFK
        Bukkit.getScheduler().runTaskTimer(plugin, this::checkAfk, 20L, 20L);
    }

    public void setAfkTimeoutMinutes(int minutes) {
        this.afkTimeoutMinutes = minutes;
    }

    public int getAfkTimeoutMinutes() {
        return afkTimeoutMinutes;
    }

    public boolean isAfk(Player player) {
        return player != null && isAfk.getOrDefault(player.getUniqueId(), false);
    }

    public String getAfkReason(Player player) {
        if (player == null) return null;
        return afkReason.get(player.getUniqueId());
    }

    public long getAfkTime(Player player) {
        if (player == null) return 0;
        Long last = lastActivity.get(player.getUniqueId());
        if (last == null) return 0;
        return System.currentTimeMillis() - last;
    }

    public void setAfk(Player player, String reason) {
        if (player == null) return;
        isAfk.put(player.getUniqueId(), true);
        afkReason.put(player.getUniqueId(), reason != null ? reason : "Ausente");
        player.setDisplayName("§7[AFK] " + player.getName());
        player.sendMessage("§7Estás ahora en modo AFK: " + (reason != null ? reason : "Ausente"));
        Bukkit.broadcastMessage("§7" + player.getName() + " se ha ido AFK: " + (reason != null ? reason : "Ausente"));
    }

    public void removeAfk(Player player) {
        if (player == null) return;
        isAfk.put(player.getUniqueId(), false);
        afkReason.remove(player.getUniqueId());
        player.setDisplayName(player.getName());
        player.sendMessage("§aYa no estás AFK.");
        Bukkit.broadcastMessage("§a" + player.getName() + " ha vuelto.");
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player == null) return;

        UUID uuid = player.getUniqueId();
        if (isAfk.getOrDefault(uuid, false)) {
            // El jugador se movió mientras estaba AFK, desactivar AFK
            removeAfk(player);
        }
        lastActivity.put(uuid, System.currentTimeMillis());
    }

    @EventHandler
    public void onPlayerChat(org.bukkit.event.player.AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (player == null) return;
        lastActivity.put(player.getUniqueId(), System.currentTimeMillis());
        if (isAfk.getOrDefault(player.getUniqueId(), false)) {
            removeAfk(player);
            event.setCancelled(true); // No enviar mensaje mientras está AFK
            player.sendMessage("§aYa no estás AFK. Tu mensaje no se envió, escríbelo de nuevo.");
        }
    }

    @EventHandler
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player == null) return;
        lastActivity.put(player.getUniqueId(), System.currentTimeMillis());
        if (isAfk.getOrDefault(player.getUniqueId(), false)) {
            removeAfk(player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (player == null) return;
        lastActivity.remove(player.getUniqueId());
        isAfk.remove(player.getUniqueId());
        afkReason.remove(player.getUniqueId());
    }
}
