package org.aegox.plugins.essentials;

import org.aegox.plugins.core.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class EssentialsManager {

    private final Main plugin;
    private final Map<UUID, Long> afkTimes = new ConcurrentHashMap<>();
    private final Map<UUID, String> afkMessages = new ConcurrentHashMap<>();

    public EssentialsManager(Main plugin) {
        this.plugin = plugin;
    }

    public boolean feed(Player player) {
        if (player == null) return false;
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.sendMessage("§aHas sido alimentado.");
        return true;
    }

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

    public boolean heal(Player player) {
        if (player == null) return false;
        player.setHealth(player.getMaxHealth());
        player.setFireTicks(0);
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.sendMessage("§aHas sido curado.");
        return true;
    }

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

    public boolean fly(Player player) {
        if (player == null) return false;
        boolean newState = !player.getAllowFlight();
        player.setAllowFlight(newState);
        player.setFlying(newState);
        player.sendMessage(newState ? "§aVuelo activado." : "§cVuelo desactivado.");
        return true;
    }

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

    public boolean gamemodePlayer(Player sender, String targetName, String modeStr) {
        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return false;
        }
        gamemode(target, modeStr);
        sender.sendMessage("§aHas cambiado el modo de juego de " + target.getName() + ".");
        target.sendMessage("§a" + sender.getName() + " ha cambiado tu modo de juego a " + modeStr + ".");
        return true;
    }

    public boolean setAfk(Player player, String reason) {
        if (player == null) return false;
        afkTimes.put(player.getUniqueId(), System.currentTimeMillis());
        afkMessages.put(player.getUniqueId(), reason != null ? reason : "Ausente");
        player.setDisplayName("§7[AFK] " + player.getName());
        player.sendMessage("§7Estás ahora en modo AFK: " + (reason != null ? reason : "Ausente"));
        Bukkit.broadcastMessage("§7" + player.getName() + " se ha ido AFK: " + (reason != null ? reason : "Ausente"));
        return true;
    }

    public boolean removeAfk(Player player) {
        if (player == null) return false;
        afkTimes.remove(player.getUniqueId());
        afkMessages.remove(player.getUniqueId());
        player.setDisplayName(player.getName());
        player.sendMessage("§aYa no estás AFK.");
        Bukkit.broadcastMessage("§a" + player.getName() + " ha vuelto.");
        return true;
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
