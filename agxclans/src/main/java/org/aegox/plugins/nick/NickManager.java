package org.aegox.plugins.nick;

import org.aegox.plugins.core.Main;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NickManager {

    private final Main plugin;
    private final Map<UUID, String> nicks = new ConcurrentHashMap<>();

    public NickManager(Main plugin) {
        this.plugin = plugin;
    }

    public boolean setNick(Player player, String nick) {
        if (player == null || nick == null || nick.trim().isEmpty()) return false;

        String uuid = player.getUniqueId().toString();
        nick = nick.trim();

        if (nick.length() > 32) {
            player.sendMessage("§cEl apodo es demasiado largo (máximo 32 caracteres).");
            return false;
        }

        nicks.put(uuid, nick);
        player.setDisplayName(nick);
        player.setPlayerListName(nick);

        plugin.getLogger().info("Nick cambiado: " + player.getName() + " -> " + nick);
        player.sendMessage("§aTu apodo ha sido cambiado a: §f" + nick);
        return true;
    }

    public boolean removeNick(Player player) {
        if (player == null) return false;
        String uuid = player.getUniqueId().toString();
        if (!nicks.containsKey(uuid)) return false;

        nicks.remove(uuid);
        player.setDisplayName(player.getName());
        player.setPlayerListName(player.getName());
        player.sendMessage("§aTu apodo ha sido eliminado.");
        return true;
    }

    public String getNick(Player player) {
        if (player == null) return null;
        return nicks.getOrDefault(player.getUniqueId().toString(), player.getName());
    }

    public boolean hasNick(Player player) {
        return player != null && nicks.containsKey(player.getUniqueId().toString());
    }

    public void clearAll() {
        nicks.clear();
    }
}
