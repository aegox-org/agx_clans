package org.aegox.plugins.events.listeners;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.player.domain.TeamPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * Chat de clan y chat de aliados.
 */
public class ChatListener implements Listener {

    private final Main plugin;

    public ChatListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        TeamPlayer tp = getTeamPlayer(player);

        if (tp == null) return;

        if (tp.isInTeamChat()) {
            event.setCancelled(true);
            String msg = event.getMessage();
            // Enviar solo a miembros del clan
            // plugin.getTeamManager().broadcastToClan(player.getClanId(), "&b[Clan]&f" + player.getName() + "&f: " + msg);
        } else if (tp.isInAllyChat()) {
            event.setCancelled(true);
            String msg = event.getMessage();
            // Enviar a miembros del clan y aliados
        }
    }

    private TeamPlayer getTeamPlayer(Player player) {
        // Obtener TeamPlayer del jugador
        return null; // Placeholder
    }
}
