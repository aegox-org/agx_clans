package org.aegox.plugins.events.listeners;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * Anclaje de respawn en hogar del clan.
 */
public class RespawnListener implements Listener {

    private final Main plugin;

    public RespawnListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());

        if (team != null && team.isAnchored()) {
            // Teleportar al hogar del clan si está anclado
            // event.setRespawnLocation(team.getHome()); // Descomentar cuando TeamHome implemente getHome()
        }
    }
}
