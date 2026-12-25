package org.aegox.plugins.essentials;

import org.aegox.plugins.core.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Gestor de comandos esenciales estilo EssentialsX:
 * /feed, /heal, /fly, /gm, etc.
 */
public class EssentialsManager {

    private final Main plugin;
    private final Map<UUID, Long> afkTimes = new java.util.HashMap<>();
    private final Map<UUID, String> afkMessages = new java.util.HashMap<>();

    public EssentialsManager(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Alimenta al jugador (llena hambre y saciedad).
     */
    public boolean feed(Player player) {
        if (player == null) return false;
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.sendMessage("§aHas sido alimentado.");
        return true;
    }

    /**
     * Alimenta a otro jugador.
     */
    public boolean feedPlayer(Player sender, String targetName) {
        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return false;
        }
        feed(target);
        sender.sendMessage("§aHas alimentado a " + target.getName() + ".");
        target.sendMessage("§a" + sender.getName() + " te ha alimentado.");
        return true;
    }

    /**
     * Cura completamente al jugador.
     */
    public boolean heal(Player player) {
        if (player == null) return false;
        player.setHealth(player.getMaxHealth());
        player.setFireTicks(0);
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.sendMessage("§aHas sido curado.");
        return true;
    }

    /**
     * Cura a otro jugador.
     */
    public boolean healPlayer(Player sender, String targetName) {
        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return false;
        }
        heal(target);
        sender.sendMessage("§aHas curado a " + target.getName() + ".");
        target.sendMessage("§a" + sender.getName() + " te ha curado.");
        return true;
    }

    /**
     * Activa/desactiva el modo vuelo para un jugador.
     */
    public boolean fly(Player player) {
        if (player == null) return false;
        boolean newState = !player.getAllowFlight();
        player.setAllowFlight(newState);
        player.setFlying(newState);
        player.sendMessage(newState ? "§aVuelo activado." : "§cVuelo desactivado.");
        return true;
    }

    /**
     * Activa/desactiva el modo vuelo para otro jugador.
     */
    public boolean flyPlayer(Player sender, String targetName) {
        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return false;
        }
        fly(target);
        sender.sendMessage("§aHas cambiado el vuelo de " + target.getName() + ".");
        target.sendMessage("§a" + sender.getName() + " ha cambiado tu vuelo.");
        return true;
    }

    /**
     * Cambia el modo de juego de un jugador.
     */
    public boolean gamemode(Player player, String modeStr) {
        if (player == null || modeStr == null) return false;
        GameMode mode;
        switch (modeStr.toLowerCase()) {
            case "survival": mode = GameMode.SURVIVAL; break;
            case "creative": mode = GameMode.CREATIVE; break;
            case "adventure": mode = GameMode.ADVENTURE; break;
            case "spectator": mode = GameMode.SPECTATOR; break;
            default:
                player.sendMessage("§cModo inválido. Usa: survival, creative, adventure, spectator");
                return false;
        }
        player.setGameMode(mode);
        player.sendMessage("§aModo cambiado a: " + mode.name());
        return true;
    }

    /**
     * Cambia el modo de juego de otro jugador.
     */
    public boolean gamemodePlayer(Player sender, String targetName, String modeStr) {
        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return false;
        }
        gamemode(target, modeStr);
        sender.sendMessage("§aHas cambiado el modo de juego de " + target.getName() + " a " + modeStr + ".");
        target.sendMessage("§a" + sender.getName() + " ha cambiado tu modo de juego a " + modeStr + ".");
        return true;
    }

    /**
     * Marca al jugador como AFK.
     */
    public void setAfk(Player player, String reason) {
        if (player == null) return;
        afkTimes.put(player.getUniqueId(), System.currentTimeMillis());
        afkMessages.put(player.getUniqueId(), reason != null ? reason : "Ausente");
        player.setDisplayName("§7[AFK] " + player.getName());
        player.sendMessage("§7Estás ahora en modo AFK: " + (reason != null ? reason : "Ausente"));
    }

    /**
     * Quita el estado AFK del jugador.
     */
    public void removeAfk(Player player) {
        if (player == null) return;
        afkTimes.remove(player.getUniqueId());
        afkMessages.remove(player.getUniqueId());
        player.setDisplayName(player.getName());
        player.sendMessage("§aYa no estás en modo AFK.");
    }

    public boolean isAfk(Player player) {
        return player != null && afkTimes.containsKey(player.getUniqueId());
    }

    public String getAfkReason(Player player) {
        if (player == null) return null;
        return afkMessages.get(player.getUniqueId());
    }

    public long getAfkTime(Player player) {
        if (player == null) return 0;
        Long t = afkTimes.get(player.getUniqueId());
        return t == null ? 0 : System.currentTimeMillis() - t;
    }

    public void removeAllAfk() {
        afkTimes.clear();
        afkMessages.clear();
    }
}
