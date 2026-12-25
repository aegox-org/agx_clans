package org.aegox.plugins.chat;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatManager implements Listener {

    private final Main plugin;
    private final Map<UUID, String> chatMode = new ConcurrentHashMap<>();
    private final Map<UUID, String> lastMsg = new ConcurrentHashMap<>();

    public ChatManager(Main plugin) {
        this.plugin = plugin;
    }

    public void setChatMode(Player player, String mode) {
        if (player == null || mode == null) return;
        chatMode.put(player.getUniqueId(), mode.toLowerCase());
        player.sendMessage("Â§aModo de chat cambiado a: " + mode.toUpperCase());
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
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        String msg = event.getMessage();

        if (team == null) {
            // No estÃ¡ en equipo, usar chat global
            broadcastGlobal(player, msg);
            event.setCancelled(true);
            return;
        }

        String mode = chatMode.getOrDefault(player.getUniqueId(), "normal");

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
                handleGlobalChat(player, msg);
                break;
        }
    }

    private void handleTeamChat(Player player, String msg) {
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (team == null) {
            player.sendMessage("Â§cNo estÃ¡s en un equipo.");
            return;
        }

        String formatted = plugin.getConfig().getString("prefixFormat", "&7[&6AGX Clans&7] ") +
                "&b[Equipo]&f" + player.getName() + "Â§f: " + msg;

        team.getMembers().forEach(uuid -> {
            Player member = plugin.getServer().getPlayer(uuid);
            if (member != null && member.isOnline()) {
                member.sendMessage(formatted);
            }
        });
    }

    private void handleAllyChat(Player player, String msg) {
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (team == null) {
            player.sendMessage("Â§cNo estÃ¡s en un equipo.");
            return;
        }

        String formatted = plugin.getConfig().getString("prefixFormat", "&7[&6AGX Clans&7] ") +
                "&d[Aliado]&f" + player.getName() + "Â§f: " + msg;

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

    private void handleGlobalChat(Player player, String msg) {
        String formatted = "Â§f" + player.getName() + "Â§7: " + msg;
        Bukkit.broadcastMessage(formatted);
    }

    private void handleLocalChat(Player player, String msg) {
        String formatted = "Â§7[Local] " + player.getName() + "Â§f: " + msg;
        player.getWorld().getPlayers().forEach(nearby -> {
            if (player.getLocation().distance(nearby.getLocation()) <= 100) {
                nearby.sendMessage(formatted);
            }
        });
    }

    public boolean msg(Player sender, String targetName, String msg) {
        if (sender == null || targetName == null || msg == null) return false;

        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            sender.sendMessage("Â§cJugador no encontrado.");
            return false;
        }

        if (target.equals(sender)) {
            sender.sendMessage("Â§cNo puedes enviarte un mensaje a ti mismo.");
            return false;
        }

        String formatted = "Â§8[Privado] Â§7" + sender.getName() + "Â§7 Â» Â§f" + target.getName() + "Â§7: " + msg;
        sender.sendMessage(formatted);
        target.sendMessage(formatted);

        lastMsg.put(sender.getUniqueId(), targetName);
        lastMsg.put(target.getUniqueId(), sender.getName());

        return true;
    }

    public boolean reply(Player sender, String message) {
        if (sender == null || message == null) return false;
        String targetName = lastMsg.get(sender.getUniqueId());
        if (targetName == null) {
            sender.sendMessage("Â§cNo tienes ningÃºn mensaje privado pendiente.");
            return false;
        }
        return msg(sender, targetName, message);
    }

    public boolean setChatMode(Player player, String modeStr) {
        if (player == null || modeStr == null) return false;
        String mode = modeStr.toLowerCase();
        Set<String> validModes = java.util.Set.of("team", "ally", "global", "local", "normal", "chat");
        if (!validModes.contains(mode)) {
            player.sendMessage("Â§cModo invÃ¡lido. Usa: team, ally, global, local, normal");
            return false;
        }
        chatMode.put(player.getUniqueId(), mode);
        player.sendMessage("Â§aModo de chat cambiado a: " + mode.toUpperCase());
        return true;
    }

    public String getChatModeString(Player player) {
        if (player == null) return "normal";
        return chatMode.getOrDefault(player.getUniqueId(), "normal");
    }
}

