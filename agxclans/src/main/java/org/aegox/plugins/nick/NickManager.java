package org.aegox.plugins.nick;

import org.aegox.plugins.core.Main;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Gestor de apodos (nicks) para jugadores.
 * Permite cambiar el nombre visible en el servidor.
 */
public class NickManager {

    private final Main plugin;
    private final Map<UUID, String> nicks = new java.util.HashMap<>();

    public NickManager(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Establece el apodo de un jugador.
     */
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

    /**
     * Elimina el apodo de un jugador (vuelve al nombre original).
     */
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

    /**
     * Obtiene el apodo actual de un jugador (o su nombre real si no tiene apodo).
     */
    public String getNick(Player player) {
        if (player == null) return null;
        return nicks.getOrDefault(player.getUniqueId().toString(), player.getName());
    }

    /**
     * Verifica si un jugador tiene un apodo activo.
     */
    public boolean hasNick(Player player) {
        return player != null && nicks.containsKey(player.getUniqueId().toString());
    }

    /**
     * Elimina todos los apodos (al reiniciar el servidor).
     */
    public void clearAll() {
        nicks.clear();
    }
}
