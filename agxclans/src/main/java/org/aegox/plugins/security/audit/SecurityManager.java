package org.aegox.plugins.security.audit;

import org.aegox.plugins.core.Main;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.regex.Pattern;

public class SecurityManager {

    private final Main plugin;
    private final RateLimiter rateLimiter;
    private final AuditLogger auditLogger;
    private final InputSanitizer inputSanitizer;

    private final Map<UUID, Long> clanJoinCooldown = new HashMap<>();
    private final Map<UUID, Long> clanCreateCooldown = new HashMap<>();
    private final Map<UUID, Long> clanLeaveCooldown = new HashMap<>();

    private final Map<UUID, Deque<Long>> commandTimestamps = new ConcurrentHashMap<>();

    private static final int MAX_COMMANDS_PER_MINUTE = 30;
    private static final int MAX_CLAN_COMMANDS_PER_MINUTE = 10;

    public SecurityManager(Main plugin) {
        this.plugin = plugin;
        this.rateLimiter = new RateLimiter(plugin);
        this.auditLogger = new AuditLogger(plugin);
        this.inputSanitizer = new InputSanitizer(plugin);
    }

    public RateLimiter getRateLimiter() { return rateLimiter; }
    public AuditLogger getAuditLogger() { return auditLogger; }
    public InputSanitizer getInputSanitizer() { return inputSanitizer; }

    public boolean canCreateClan(Player player) {
        UUID uuid = player.getUniqueId();
        Long expiry = clanCreateCooldown.get(uuid);
        if (expiry != null && System.currentTimeMillis() < expiry) {
            long remaining = (expiry - System.currentTimeMillis()) / 1000;
            player.sendMessage("§cDebes esperar §b" + remaining + "§c segundos antes de crear un nuevo clan");
            return false;
        }
        return true;
    }

    public boolean canJoinClan(Player player) {
        UUID uuid = player.getUniqueId();
        Long expiry = clanJoinCooldown.get(uuid);
        if (expiry != null && System.currentTimeMillis() < expiry) {
            long remaining = (expiry - System.currentTimeMillis()) / 1000;
            player.sendMessage("§cDebes esperar §b" + remaining + "§c segundos antes de unirte a un clan");
            return false;
        }
        return true;
    }

    public boolean canLeaveClan(Player player) {
        UUID uuid = player.getUniqueId();
        Long expiry = clanLeaveCooldown.get(uuid);
        if (expiry != null && System.currentTimeMillis() < expiry) {
            long remaining = (expiry - System.currentTimeMillis()) / 1000;
            player.sendMessage("§cDebes esperar §b" + remaining + "§c segundos antes de salir de un clan");
            return false;
        }
        return true;
    }

    public void setCreateCooldown(Player player, int seconds) {
        clanCreateCooldown.put(player.getUniqueId(), System.currentTimeMillis() + (seconds * 1000L));
    }

    public void setJoinCooldown(Player player, int seconds) {
        clanJoinCooldown.put(player.getUniqueId(), System.currentTimeMillis() + (seconds * 1000L));
    }

    public void setLeaveCooldown(Player player, int seconds) {
        clanLeaveCooldown.put(player.getUniqueId(), System.currentTimeMillis() + (seconds * 1000L));
    }

    public boolean isValidClanName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        if (name.length() < 2 || name.length() > 32) return false;
        return inputSanitizer.isSafe(name);
    }

    public boolean isValidWarpName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        return inputSanitizer.isSafe(name);
    }

    public boolean isValidDescription(String description) {
        if (description == null) return true;
        return inputSanitizer.isSafe(description);
    }

    public boolean canExecuteCommand(Player player, String command) {
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        long oneMinuteAgo = now - 60000;

        commandTimestamps.computeIfAbsent(uuid, k -> new LinkedList<>());
        Deque<Long> timestamps = commandTimestamps.get(uuid);
        timestamps.removeIf(t -> t < oneMinuteAgo);

        int totalCommands = timestamps.size();
        int clanCmdLimit = MAX_CLAN_COMMANDS_PER_MINUTE;

        String commandLower = command.toLowerCase();
        if (commandLower.startsWith("/clan") || commandLower.startsWith("/aegoxclan") || commandLower.startsWith("/agxclan")) {
            if (totalCommands >= clanCmdLimit) {
                player.sendMessage("§cEstás enviando demasiados comandos de clan. Espera un momento.");
                return false;
            }
        } else if (totalCommands >= MAX_COMMANDS_PER_MINUTE) {
            player.sendMessage("§cEstás enviando demasiados comandos. Espera un momento.");
            return false;
        }

        timestamps.add(now);
        return true;
    }

    public void logAction(String actor, String action, String target, String details) {
        auditLogger.log(actor, action, target, details);
    }

    public boolean isValidClanName(String name, Player player) {
        if (!isValidClanName(name)) {
            player.sendMessage("§cEl nombre del equipo no es válido: " + inputSanitizer.getUnsafeReason(name));
            return false;
        }
        return true;
    }

    public boolean isValidWarpName(String name, Player player) {
        if (!isValidWarpName(name)) {
            player.sendMessage("§cEl nombre del warp no es válido: " + inputSanitizer.getUnsafeReason(name));
            return false;
        }
        return true;
    }
}
