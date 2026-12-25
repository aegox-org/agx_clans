package org.aegox.plugins.extensions.discord;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.extensions.api.AGX ClansExtension;
import org.aegox.plugins.extensions.api.ExtensionInfo;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

/**
 * ExtensiÃ³n de Discord para AGX Clans / AGX Clans.
 *
 * <p>Permite enviar notificaciones a Discord mediante webhooks cuando ocurren
 * eventos importantes en el servidor (creaciÃ³n de equipo, disoluciÃ³n, abandono,
 * uniÃ³n, etc.). Cada extensiÃ³n de Discord tiene su propia URL de webhook y
 * configuraciÃ³n independiente.</p>
 */
public class DiscordExtension implements AGX ClansExtension {

    private final DiscordWebhookManager webhookManager;
    private Main plugin;
    private boolean enabled = false;

    public DiscordExtension() {
        this.webhookManager = new DiscordWebhookManager();
    }

    @Override
    public String getName() {
        return "DiscordExtension";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String getAuthor() {
        return "AGX Clans Team";
    }

    @Override
    public String getDescription() {
        return "EnvÃ­a notificaciones de eventos de clanes a Discord vÃ­a webhooks.";
    }

    @Override
    public void onEnable(Main plugin) {
        this.plugin = plugin;

        // Cargar configuraciÃ³n desde el config.yml del plugin principal
        String webhookUrl = plugin.getConfig().getString("extensions.discord.webhookUrl", "");
        boolean sendJoin = plugin.getConfig().getBoolean("extensions.discord.notifyJoin", true);
        boolean sendLeave = plugin.getConfig().getBoolean("extensions.discord.notifyLeave", true);
        boolean sendCreate = plugin.getConfig().getBoolean("extensions.discord.notifyCreate", true);
        boolean sendDisband = plugin.getConfig().getBoolean("extensions.discord.notifyDisband", true);
        boolean sendAlly = plugin.getConfig().getBoolean("extensions.discord.notifyAlly", true);
        boolean sendNeutral = plugin.getConfig().getBoolean("extensions.discord.notifyNeutral", true);

        webhookManager.setWebhookUrl(webhookUrl);
        webhookManager.setNotifyJoin(sendJoin);
        webhookManager.setNotifyLeave(sendLeave);
        webhookManager.setNotifyCreate(sendCreate);
        webhookManager.setNotifyDisband(sendDisband);
        webhookManager.setNotifyAlly(sendAlly);
        webhookManager.setNotifyNeutral(sendNeutral);

        // Registrar listeners de Bukkit
        plugin.getServer().getPluginManager().registerEvents(new DiscordListener(webhookManager), plugin);

        enabled = true;
        plugin.getLogger().info("[DiscordExtension] Habilitada. Webhook: " + (webhookUrl != null && !webhookUrl.isEmpty() ? "configurado" : "no configurado"));
    }

    @Override
    public void onDisable(Main plugin) {
        enabled = false;
        plugin.getLogger().info("[DiscordExtension] Deshabilitada.");
    }

    @Override
    public java.util.Set<String> getPermissions() {
        java.util.Set<String> perms = new java.util.HashSet<>();
        perms.add("agxclans.discord.chatspy");
        perms.add("agxclans.discord.admin");
        return perms;
    }

    /**
     * EnvÃ­a un mensaje personalizado al webhook de Discord (para uso de otras extensiones o comandos).
     */
    public void sendWebhookMessage(String title, String description, int color) {
        if (enabled && webhookManager.hasWebhook()) {
            webhookManager.sendWebhook(title, description, color);
        }
    }

    /**
     * Notifica la creaciÃ³n de un equipo.
     */
    public void onTeamCreated(String teamName, String ownerName, String tag) {
        if (!enabled || !webhookManager.isNotifyCreate()) return;
        webhookManager.sendTeamCreated(teamName, ownerName, tag);
    }

    /**
     * Notifica la disoluciÃ³n de un equipo.
     */
    public void onTeamDisbanded(String teamName, String disbanderName) {
        if (!enabled || !webhookManager.isNotifyDisband()) return;
        webhookManager.sendTeamDisbanded(teamName, disbanderName);
    }

    /**
     * Notifica que un jugador se uniÃ³ a un equipo.
     */
    public void onPlayerJoinedTeam(String playerName, String teamName) {
        if (!enabled || !webhookManager.isNotifyJoin()) return;
        webhookManager.sendPlayerJoinedTeam(playerName, teamName);
    }

    /**
     * Notifica que un jugador abandonÃ³ un equipo.
     */
    public void onPlayerLeftTeam(String playerName, String teamName) {
        if (!enabled || !webhookManager.isNotifyLeave()) return;
        webhookManager.sendPlayerLeftTeam(playerName, teamName);
    }

    /**
     * Notifica una alianza entre equipos.
     */
    public void onAllyFormed(String teamA, String teamB) {
        if (!enabled || !webhookManager.isNotifyAlly()) return;
        webhookManager.sendAllyFormed(teamA, teamB);
    }

    /**
     * Notifica que se rompiÃ³ una alianza.
     */
    public void onAllyRemoved(String teamA, String teamB) {
        if (!enabled || !webhookManager.isNotifyNeutral()) return;
        webhookManager.sendAllyRemoved(teamA, teamB);
    }

    /**
     * Devuelve informaciÃ³n de la extensiÃ³n.
     */
    public ExtensionInfo getExtensionInfo() {
        return new ExtensionInfo(getName(), getVersion(), getAuthor(), getDescription(), null);
    }

    /**
     * Listener interno de eventos de Bukkit para Discord.
     */
    public static class DiscordListener implements Listener {
        private final DiscordWebhookManager webhookManager;

        public DiscordListener(DiscordWebhookManager webhookManager) {
            this.webhookManager = webhookManager;
        }

        @EventHandler
        public void onPlayerJoin(PlayerJoinEvent event) {
            // AquÃ­ se podrÃ­a integrar con el TeamManager para saber a quÃ© equipo se une
            // Por ahora es un esqueleto para futuras integraciones
        }

        @EventHandler
        public void onPlayerQuit(PlayerQuitEvent event) {
            // Similar
        }
    }
}

