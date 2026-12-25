package org.aegox.plugins.integrations.discord;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class DiscordWebhookManager {

    private final Main plugin;
    private final HttpClient httpClient;
    private String serverWebhookUrl;
    private final Map<String, String> clanWebhookUrls = new HashMap<>();

    public DiscordWebhookManager(Main plugin) {
        this.plugin = plugin;
        this.httpClient = HttpClient.newHttpClient();
        loadConfig();
    }

    private void loadConfig() {
        this.serverWebhookUrl = plugin.getConfig().getString("discord.serverWebhookUrl", "");
    }

    public void setWebhookUrl(String url) {
        this.serverWebhookUrl = url;
    }

    public boolean hasWebhook() {
        return serverWebhookUrl != null && !serverWebhookUrl.isEmpty();
    }

    public boolean isNotifyJoin() {
        return notifyJoin;
    }

    public void setNotifyJoin(boolean notifyJoin) {
        this.notifyJoin = notifyJoin;
    }

    public boolean isNotifyLeave() {
        return notifyLeave;
    }

    public void setNotifyLeave(boolean notifyLeave) {
        this.notifyLeave = notifyLeave;
    }

    public boolean isNotifyCreate() {
        return notifyCreate;
    }

    public void setNotifyCreate(boolean notifyCreate) {
        this.notifyCreate = notifyCreate;
    }

    public boolean isNotifyDisband() {
        return notifyDisband;
    }

    public void setNotifyDisband(boolean notifyDisband) {
        this.notifyDisband = notifyDisband;
    }

    public boolean isNotifyAlly() {
        return notifyAlly;
    }

    public void setNotifyAlly(boolean notifyAlly) {
        this.notifyAlly = notifyAlly;
    }

    public boolean isNotifyNeutral() {
        return notifyNeutral;
    }

    public void setNotifyNeutral(boolean notifyNeutral) {
        this.notifyNeutral = notifyNeutral;
    }

    private boolean notifyJoin = true;
    private boolean notifyLeave = true;
    private boolean notifyCreate = true;
    private boolean notifyDisband = true;
    private boolean notifyAlly = true;
    private boolean notifyNeutral = true;

    public void sendWebhook(String title, String description, int color) {
        if (!hasWebhook()) return;

        try {
            String json = """
                {
                    "embeds": [{
                        "title": "%s",
                        "description": "%s",
                        "color": %d
                    }]
                }
        """.formatted(escapeJson(title), escapeJson(description), color);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(serverWebhookUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() >= 400) {
                            System.err.println("[DiscordWebhook] Error enviando webhook: HTTP " + response.statusCode());
                        }
                    })
                    .exceptionally(ex -> {
                        System.err.println("[DiscordWebhook] Error enviando webhook: " + ex.getMessage());
                        return null;
                    });
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Error construyendo webhook de Discord", e);
        }
    }

    public void sendTeamCreated(Team clan, String creatorName) {
        String title = "Nuevo equipo creado";
        String description = "El equipo **" + clan.getName() + "** fue creado por **" + creatorName + "**";
        sendWebhook(title, description, 0x00AE86);
        sendClanNotification(clan.getId().toString(), "Equipo creado", "Tu equipo ha sido creado exitosamente.");
    }

    public void sendTeamDisbanded(Team clan, String disbanderName) {
        String title = "Equipo disuelto";
        String description = "El equipo **" + clan.getName() + "** ha sido disuelto por **" + disbanderName + "**";
        sendWebhook(title, description, 0xFF0000);
        sendClanNotification(clan.getId().toString(), "Equipo disuelto", "Tu equipo ha sido disuelto.");
    }

    public void sendPlayerJoinedTeam(String playerName, String teamName) {
        String title = "Nuevo miembro";
        String description = "**" + playerName + "** se ha unido al equipo **" + teamName + "**.";
        sendClanNotification(null, title, description);
    }

    public void sendPlayerLeftTeam(String playerName, String teamName) {
        String title = "Miembro salió";
        String description = "**" + playerName + "** ha salido del equipo **" + teamName + "**.";
        sendClanNotification(null, title, description);
    }

    public void sendAllyFormed(String teamA, String teamB) {
        String title = "Nueva alianza";
        String description = "Los equipos **" + teamA + "** y **" + teamB + "** ahora son aliados.";
        sendWebhook(title, description, 0x00AAFF);
        sendClanNotification(null, title, description);
    }

    public void sendAllyRemoved(String teamA, String teamB) {
        String title = "Alianza terminada";
        String description = "Los equipos **" + teamA + "** y **" + teamB + "** ya no son aliados.";
        sendWebhook(title, description, 0xFF0000);
    }

    public void sendClanNotification(String clanId, String title, String description) {
        String webhookUrl = clanWebhookUrls.get(clanId);
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            if (serverWebhookUrl != null && !serverWebhookUrl.isEmpty()) {
                sendWebhook(title, description, 0x5865F2);
            }
            return;
        }
        sendWebhook(title, description, 0x5865F2);
    }

    public void setClanWebhookUrl(String clanId, String url) {
        clanWebhookUrls.put(clanId, url);
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
