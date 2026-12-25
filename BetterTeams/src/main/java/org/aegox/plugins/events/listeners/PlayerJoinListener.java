package org.aegox.plugins.events.listeners;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.player.domain.TeamPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Maneja la unión y salida de jugadores del servidor.
 * Carga/descarga datos de TeamPlayer.
 */
public class PlayerJoinListener implements Listener {

    private final Main plugin;

    public PlayerJoinListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        TeamPlayer tp = new TeamPlayer(player);
        // Aquí se cargaría el rol del jugador desde storage
        plugin.getLogger().info("Jugador unido: " + player.getName());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        // Guardar datos antes de salir
        plugin.getLogger().info("Jugador salió: " + player.getName());
    }
}
