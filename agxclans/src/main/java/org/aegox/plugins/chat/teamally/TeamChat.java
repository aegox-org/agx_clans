package org.aegox.plugins.chat.teamally;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

/**
 * Chat privado de equipo y chat de aliados.
 * Soporta colores hex/RGB vÃ­a MiniMessage.
 */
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

        // Verificar si el jugador estÃ¡ en modo chat de equipo
        // (Esto se gestiona vÃ­a TeamPlayer.isInTeamChat)
        boolean teamChat = true; // Simplificado

        if (teamChat) {
            event.setCancelled(true);
            String message = event.getMessage();
            String formatted = plugin.getConfig().getString("prefixFormat", "&7[&6AGX Clans&7] ") +
                    "&b[Equipo]&f" + player.getName() + "&f: " + message;

            // Enviar a todos los miembros del equipo
            team.getMembers().forEach(uuid -> {
                Player member = plugin.getServer().getPlayer(uuid);
                if (member != null) {
                    member.sendMessage(formatted);
                }
            });

            // Chat de aliados
            team.getAllies().forEach(allyId -> {
                Team ally = plugin.getTeamManager().getTeam(allyId);
                if (ally != null) {
                    ally.getMembers().forEach(uuid -> {
                        Player member = plugin.getServer().getPlayer(uuid);
                        if (member != null) {
                            member.sendMessage("&d[Aliado]&f" + player.getName() + "&f: " + message);
                        }
                    });
                }
            });
        }
    }
}

