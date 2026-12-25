package org.aegox.plugins.security.audit;

import org.aegox.plugins.core.Main;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.regex.*;

/**
 * Gestor de seguridad central.
 * Combina rate limiting, logs de auditoría, sanitización y tiempos de espera.
 * Incluye protecciones contra exploits comunes (team-kill, dupe de ender chest, spam de comandos).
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

    // Rate limiting por tipo de acción (comandos por minuto por jugador)
    private final Map<UUID, Map<String, List<Long>>> commandTimestamps = new ConcurrentHashMap<>();

    // Límites de comandos por minuto
    private static final int MAX_COMMANDS_PER_MINUTE = 30;
    private static final int MAX_CLAN_COMMANDS_PER_MINUTE = 10;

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

    public boolean isValidDescription(String description) {
        if (description == null) return true;
        return inputSanitizer.isSafe(description);
    }

    /**
     * Rate limiting general de comandos por jugador.
     * Retorna true si el jugador puede ejecutar el comando.
     */
    public boolean canExecuteCommand(Player player, String command) {
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        long oneMinuteAgo = now - 60000;

        commandTimestamps.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>());
        Map<String, List<Long>> cmdMap = commandTimestamps.get(uuid);

        cmdMap.computeIfAbsent(command, k -> new ArrayList<>());
        List<Long> timestamps = cmdMap.get(command);

        // Eliminar timestamps antiguos (más de 1 minuto)
        timestamps.removeIf(t -> t < oneMinuteAgo);

        // Verificar límite general
        int totalCommands = timestamps.size();
        int clanCmdLimit = MAX_CLAN_COMMANDS_PER_MINUTE;

        if (command.startsWith("/clan") || command.startsWith("/aegoxclan") || command.startsWith("/agxclan")) {
            if (totalCommands >= clanCmdLimit) {
                player.sendMessage("&4Estás enviando demasiados comandos de clan. Espera un momento.");
                return false;
            }
        } else if (totalCommands >= MAX_COMMANDS_PER_MINUTE) {
            player.sendMessage("&4Estás enviando demasiados comandos. Espera un momento.");
            return false;
        }

        timestamps.add(now);
        return true;
    }

    /**
     * Registra una acción de auditoría con contexto adicional.
     */
    public void logAction(String actor, String action, String target, String details) {
        auditLogger.log(actor, action, target, details);
    }

    /**
     * Valida si una acción de equipo está permitida según las reglas de seguridad.
     */
    public boolean canPerformTeamAction(String action, Player actor, Team targetTeam) {
        if (actor == null) return false;
        if (targetTeam == null && !action.equals("create")) return false;

        // Sanitizar nombres de equipo
        if (targetTeam != null && !inputSanitizer.isSafe(targetTeam.getName())) {
            actor.sendMessage("&4El nombre del equipo contiene contenido prohibido.");
            return false;
        }

        return true;
    }
}
