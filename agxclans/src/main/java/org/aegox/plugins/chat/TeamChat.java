package org.aegox.plugins.chat.teamally;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class TeamChat implements Listener {

    private final Main plugin;

    public TeamChat(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());

        if (team == null) return;

        // Si el jugador estÃ¡ en modo chat de equipo
        if (plugin.getTeamManager().isInTeamChat(player)) {
            event.setCancelled(true);
            String message = event.getMessage();
            String formatted = plugin.getConfig().getString("prefixFormat", "&7[&6AGX Clans&7] ") +
                    "&b[Equipo]&f" + player.getName() + "Â§f: " + message;

            // Enviar a todos los miembros del equipo
            team.getMembers().forEach(uuid -> {
                Player member = plugin.getServer().getPlayer(uuid);
                if (member != null && member.isOnline()) {
                    member.sendMessage(formatted);
                }
            });
        } else if (plugin.getTeamManager().isInAllyChat(player)) {
            event.setCancelled(true);
            String message = event.getMessage();
            String formatted = plugin.getConfig().getString("prefixFormat", "&7[&6AGX Clans&7] ") +
                    "&d[Aliado]&f" + player.getName() + "Â§f: " + message;

            // Enviar a miembros del equipo y aliados
            team.getMembers().forEach(uuid -> {
                Player member = plugin.getServer().getPlayer(uuid);
                if (member != null && member.isOnline()) {
                    member.sendMessage(formatted);
                }
            });

            team.getAllies().forEach(allyId -> {
                Team ally = plugin.getTeamManager().getTeam(allyId);
                if (ally != null) {
                    ally.getMembers().forEach(uuid -> {
                        Player member = plugin.getServer().getPlayer(uuid);
                        if (member != null && member.isOnline()) {
                            member.sendMessage(formatted);
                        }
                    });
                }
            });
        }
    }
}

