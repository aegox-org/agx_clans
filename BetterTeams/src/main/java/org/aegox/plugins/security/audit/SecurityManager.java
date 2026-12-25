package org.aegox.plugins.security.audit;

import org.aegox.plugins.core.Main;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Gestor de seguridad central.
 * Combina rate limiting, logs de auditoría, sanitización y tiempos de espera.
 */
public class SecurityManager {

    private final Main plugin;
    private final RateLimiter rateLimiter;
    private final AuditLogger auditLogger;
    private final InputSanitizer inputSanitizer;

    // Tiempos de espera configurables (en segundos)
    private final Map<UUID, Long> clanJoinCooldown = new HashMap<>();
    private final Map<UUID, Long> clanCreateCooldown = new HashMap<>();
    private final Map<UUID, Long> clanLeaveCooldown = new HashMap<>();

    public SecurityManager(Main plugin) {
        this.plugin = plugin;
        this.rateLimiter = new RateLimiter(plugin);
        this.auditLogger = new AuditLogger(plugin);
        this.inputSanitizer = new InputSanitizer(plugin);
    }

    public RateLimiter getRateLimiter() {
        return rateLimiter;
    }

    public AuditLogger getAuditLogger() {
        return auditLogger;
    }

    public InputSanitizer getInputSanitizer() {
        return inputSanitizer;
    }

    public boolean canCreateClan(Player player) {
        UUID uuid = player.getUniqueId();
        Long expiry = clanCreateCooldown.get(uuid);
        if (expiry != null && System.currentTimeMillis() < expiry) {
            long remaining = (expiry - System.currentTimeMillis()) / 1000;
            player.sendMessage("&4Debes esperar &b" + remaining + "&4 segundos antes de crear un nuevo clan");
            return false;
        }
        return true;
    }

    public boolean canJoinClan(Player player) {
        UUID uuid = player.getUniqueId();
        Long expiry = clanJoinCooldown.get(uuid);
        if (expiry != null && System.currentTimeMillis() < expiry) {
            long remaining = (expiry - System.currentTimeMillis()) / 1000;
            player.sendMessage("&4Debes esperar &b" + remaining + "&4 segundos antes de unirte a un clan");
            return false;
        }
        return true;
    }

    public boolean canLeaveClan(Player player) {
        UUID uuid = player.getUniqueId();
        Long expiry = clanLeaveCooldown.get(uuid);
        if (expiry != null && System.currentTimeMillis() < expiry) {
            long remaining = (expiry - System.currentTimeMillis()) / 1000;
            player.sendMessage("&4Debes esperar &b" + remaining + "&4 segundos antes de salir de un clan");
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
}
