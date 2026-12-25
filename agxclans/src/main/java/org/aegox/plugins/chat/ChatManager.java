package org.aegox.plugins.chat;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor de chat avanzado.
 * Incluye: chat privado (/msg, /r), chat de equipo (/team chat), chat de aliados (/allychat),
 * chat global (/global), chat local (/local cerca), y chat de aliados.
 */
public class ChatManager implements Listener {

    private final Main plugin;
    private final Map<UUID, String> chatMode = new ConcurrentHashMap<>(); // playerUuid -> mode (team, ally, global, local, normal)
    private final Map<UUID, String> lastMsg = new ConcurrentHashMap<>(); // playerUuid -> last person they messaged (for /r)

    public ChatManager(Main plugin) {
        this.plugin = plugin;
    }

    public void setChatMode(Player player, String mode) {
        if (player == null || mode == null) return;
        chatMode.put(player.getUniqueId(), mode.toLowerCase());
        player.sendMessage("§aModo de chat cambiado a: " + mode.toUpperCase());
    }

    public String getChatMode(Player player) {
        if (player == null) return "normal";
        return chatMode.getOrDefault(player.getUniqueId(), "normal");
    }

    public void setLastMsg(Player player, String targetName) {
        if (player == null || targetName == null) return;
        lastMsg.put(player.getUniqueId(), targetName);
    }

    public String getLastMsg(Player player) {
        if (player == null) return null;
        return lastMsg.get(player.getUniqueId());
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String msg = event.getMessage();
        String mode = getChatMode(player);

        event.setCancelled(true);

        switch (mode) {
            case "team":
                handleTeamChat(player, msg);
                break;
            case "ally":
                handleAllyChat(player, msg);
                break;
            case "global":
                handleGlobalChat(player, msg);
                break;
            case "local":
                handleLocalChat(player, msg);
                break;
            default:
                // Normal chat (global por defecto)
                handleGlobalChat(player, msg);
                break;
        }
    }

    private void handleTeamChat(Player player, String msg) {
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (team == null) {
            player.sendMessage("§cNo estás en un equipo.");
            return;
        }

        String formatted = "§b[Equipo] " + player.getName() + "§f: " + msg;
        for (UUID member : team.getMembers()) {
            Player memberPlayer = plugin.getServer().getPlayer(member);
            if (memberPlayer != null) {
                memberPlayer.sendMessage(formatted);
            }
        }
    }

    private void handleAllyChat(Player player, String msg) {
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (team == null) {
            player.sendMessage("§cNo estás en un equipo.");
            return;
        }

        String formatted = "§d[Aliado] " + player.getName() + "§f: " + msg;

        // Enviar a miembros de este equipo
        for (UUID member : team.getMembers()) {
            Player memberPlayer = plugin.getServer().getPlayer(member);
            if (memberPlayer != null) {
                memberPlayer.sendMessage(formatted);
            }
        }

        // Enviar a miembros de equipos aliados
        for (UUID allyId : team.getAllies()) {
            Team ally = plugin.getTeamManager().getTeam(allyId);
            if (ally != null) {
                for (UUID member : ally.getMembers()) {
                    Player memberPlayer = plugin.getServer().getPlayer(member);
                    if (memberPlayer != null) {
                        memberPlayer.sendMessage(formatted);
                    }
                }
            }
        }
    }

    private void handleGlobalChat(Player player, String msg) {
        String formatted = "§f" + player.getName() + "§7: " + msg;
        Bukkit.broadcastMessage(formatted);
    }

    private void handleLocalChat(Player player, String msg) {
        String formatted = "§7[Local] " + player.getName() + "§f: " + msg;
        // Enviar solo a jugadores cercanos (radio de 100 bloques)
        for (Player nearby : player.getWorld().getPlayers()) {
            if (player.getLocation().distance(nearby.getLocation()) <= 100) {
                nearby.sendMessage(formatted);
            }
        }
    }

    /**
     * Comando /msg o /tell - mensaje privado a otro jugador.
     */
    public boolean msg(Player sender, String targetName, String message) {
        if (sender == null || targetName == null || message == null) return false;

        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return false;
        }

        if (target.equals(sender)) {
            sender.sendMessage("§cNo puedes enviarte un mensaje a ti mismo.");
            return false;
        }

        String formatted = "§8[Privado] §7" + sender.getName() + " §7▶ §7" + target.getName() + "§7: " + message;
        sender.sendMessage(formatted);
        target.sendMessage(formatted);

        // Guardar para /r
        lastMsg.put(sender.getUniqueId(), targetName);
        lastMsg.put(target.getUniqueId(), sender.getName());

        return true;
    }

    /**
     * Comando /r - responder al último mensaje privado.
     */
    public boolean reply(Player sender, String message) {
        if (sender == null || message == null) return false;
        String targetName = lastMsg.get(sender.getUniqueId());
        if (targetName == null) {
            sender.sendMessage("§cNo tienes ningún mensaje privado pendiente.");
            return false;
        }
        return msg(sender, targetName, message);
    }

    /**
     * Cambiar el modo de chat de un jugador.
     */
    public boolean setChatMode(Player player, String modeStr) {
        if (player == null || modeStr == null) return false;
        String mode = modeStr.toLowerCase();
        Set<String> validModes = java.util.Set.of("team", "ally", "global", "local", "normal", "chat");
        if (!validModes.contains(mode)) {
            player.sendMessage("§cModo inválido. Usa: team, ally, global, local, normal");
            return false;
        }
        chatMode.put(player.getUniqueId(), mode);
        player.sendMessage("§aModo de chat cambiado a: " + mode.toUpperCase());
        return true;
    }

    /**
     * Obtener el modo de chat actual de un jugador.
     */
    public String getChatModeString(Player player) {
        if (player == null) return "normal";
        return chatMode.getOrDefault(player.getUniqueId(), "normal");
    }
}
