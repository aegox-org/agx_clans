package org.aegox.plugins.security.audit;

import org.aegox.plugins.core.Main;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

/**
 * Logger de auditoría para acciones de clanes.
 * Registra quién creó, disolvió, promovió, etc.
 */
public class AuditLogger {

    private final Main plugin;
    private final Path logFile;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AuditLogger(Main plugin) {
        this.plugin = plugin;
        Path logsDir = plugin.getDataFolder().toPath().resolve("logs");
        try {
            Files.createDirectories(logsDir);
        } catch (IOException e) {
            plugin.getLogger().warning("No se pudo crear directorio de logs: " + e.getMessage());
        }
        this.logFile = logsDir.resolve("audit.log");
    }

    public void log(String actor, String action, String target, String details) {
        String timestamp = formatter.format(LocalDateTime.now());
        String entry = String.format("[%s] ACTOR=%s ACTION=%s TARGET=%s DETAILS=%s%n",
                timestamp, actor, action, target, details);

        try {
            Files.write(logFile, entry.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            plugin.getLogger().warning("No se pudo escribir log de auditoría: " + e.getMessage());
        }

        plugin.getLogger().info("[AUDIT] " + actor + " -> " + action + " -> " + target);
    }

    public void logClanCreated(String actor, String clanName, String clanTag) {
        log(actor, "CLAN_CREATED", clanName, "Tag: " + clanTag);
    }

    public void logClanDisbanded(String actor, String clanName) {
        log(actor, "CLAN_DISBANDED", clanName, "");
    }

    public void logClanPromoted(String actor, String targetPlayer, String clanName, String oldRole, String newRole) {
        log(actor, "CLAN_PROMOTED", targetPlayer, "Clan: " + clanName + " Rol: " + oldRole + " -> " + newRole);
    }

    public void logClanKicked(String actor, String targetPlayer, String clanName) {
        log(actor, "CLAN_KICKED", targetPlayer, "Clan: " + clanName);
    }

    public void logClanBanned(String actor, String targetPlayer, String clanName) {
        log(actor, "CLAN_BANNED", targetPlayer, "Clan: " + clanName);
    }

    public void logWarDeclared(String actorClan, String targetClan) {
        log(actorClan, "WAR_DECLARED", targetClan, "");
    }

    public List<String> readLastEntries(int lines) {
        List<String> entries = new ArrayList<>();
        if (!Files.exists(logFile)) return entries;
        try {
            List<String> all = Files.readAllLines(logFile);
            int start = Math.max(0, all.size() - lines);
            for (int i = start; i < all.size(); i++) {
                entries.add(all.get(i));
            }
        } catch (IOException e) {
            plugin.getLogger().warning("No se pudo leer log de auditoría: " + e.getMessage());
        }
        return entries;
    }
}
