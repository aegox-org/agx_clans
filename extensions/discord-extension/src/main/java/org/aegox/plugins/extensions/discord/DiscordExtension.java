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
import java.util.logging.Level;

public class DiscordExtension implements AGX ClansExtension {

    private DiscordWebhookManager webhookManager;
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
        return "aegox";
    }

    @Override
    public String getDescription() {
        return "EnvÃ­a notificaciones de eventos de clanes a Discord vÃ­a webhook";
    }

    @Override
    public void onEnable(Main plugin) {
        this.plugin = plugin;

        String webhookUrl = plugin.getConfig().getString("extensions.discord.webhookUrl", "");
        boolean notifyJoin = plugin.getConfig().getBoolean("extensions.discord.notifyJoin", true);
        boolean sendLeave = plugin.getConfig().getBoolean("extensions.discord.notifyLeave", true);
        boolean sendCreate = plugin.getConfig().getBoolean("extensions.discord.notifyCreate", true);
        boolean sendDisband = plugin.getConfig().getBoolean("extensions.discord.notifyDisband", true);

        webhookManager.setWebhookUrl(webhookUrl);
        webhookManager.setNotifyJoin(notifyJoin);
        webhookManager.setNotifyLeave(sendLeave);
        webhookManager.setNotifyCreate(sendCreate);
        webhookManager.setNotifyDisband(sendDisband);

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
    public boolean isEnabled() {
        return enabled;
    }

    public void sendWebhookMessage(String title, String description, int color) {
        if (enabled && webhookManager.hasWebhook()) {
            webhookManager.sendWebhook(title, description, color);
        }
    }

    public void onTeamCreated(String teamName, String ownerName, String tag) {
        if (!enabled || !webhookManager.isNotifyCreate()) return;
        webhookManager.sendTeamCreated(teamName, ownerName, tag);
    }

    public void onTeamDisbanded(String teamName, String disbanderName) {
        if (!enabled || !webhookManager.isNotifyDisband()) return;
        webhookManager.sendTeamDisbanded(teamName, disbanderName);
    }

    public void onPlayerJoinedTeam(String playerName, String teamName) {
        if (!enabled || !webhookManager.isNotifyJoin()) return;
        webhookManager.sendPlayerJoinedTeam(playerName, teamName);
    }

    public void onPlayerLeftTeam(String playerName, String teamName) {
        if (!enabled || !webhookManager.isNotifyLeave()) return;
        webhookManager.sendPlayerLeftTeam(playerName, teamName);
    }

    public void onAllyFormed(String teamA, String teamB) {
        if (!enabled || !webhookManager.isNotifyAlly()) return;
        webhookManager.sendAllyFormed(teamA, teamB);
    }

    public void onAllyRemoved(String teamA, String teamB) {
        if (!enabled || !webhookManager.isNotifyNeutral()) return;
        webhookManager.sendAllyRemoved(teamA, teamB);
    }

    public ExtensionInfo getExtensionInfo() {
        return new ExtensionInfo(getName(), getVersion(), getAuthor(), getDescription(), null);
    }

    public static class DiscordListener implements Listener {

        private final DiscordWebhookManager webhookManager;

        public DiscordListener(DiscordWebhookManager webhookManager) {
            this.webhookManager = webhookManager;
        }

        @EventHandler
        public void onPlayerJoin(PlayerJoinEvent event) {
            // AquÃ­ se podrÃ­a integrar con TeamManager para saber a quÃ© equipo se une
        }

        @EventHandler
        public void onPlayerQuit(PlayerQuitEvent event) {
            // Similar
        }
    }
}

