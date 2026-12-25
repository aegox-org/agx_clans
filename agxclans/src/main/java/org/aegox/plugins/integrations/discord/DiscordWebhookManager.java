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

/**
 * Gestor de webhooks de Discord.
 * Nivel 1: Canal oficial del servidor (envía a un canal fijo).
 * Nivel 2: Canal del clan (cada clan puede configurar su propio webhook).
 */
public class DiscordWebhookManager {

    private final Main plugin;
    private final HttpClient httpClient;
    private String serverWebhookUrl; // Nivel 1: canal oficial del servidor
    private final Map<String, String> clanWebhookUrls = new HashMap<>(); // Nivel 2: clanId -> webhook URL

    public DiscordWebhookManager(Main plugin) {
        this.plugin = plugin;
        this.httpClient = HttpClient.newHttpClient();
        loadConfig();
    }

    private void loadConfig() {
        // Cargar webhook del servidor desde config.yml
        this.serverWebhookUrl = plugin.getConfig().getString("discord.serverWebhookUrl", "");
        // Los webhooks de clan se cargan desde storage o config
    }

    public void setServerWebhookUrl(String url) {
        this.serverWebhookUrl = url;
    }

    public void setClanWebhookUrl(String clanId, String url) {
        clanWebhookUrls.put(clanId, url);
    }

    public void sendServerNotification(String title, String description) {
        if (serverWebhookUrl == null || serverWebhookUrl.isEmpty()) return;
        sendWebhook(serverWebhookUrl, title, description, 0x00AE86); // Color verde por defecto
    }

    public void sendClanNotification(String clanId, String title, String description) {
        String url = clanWebhookUrls.get(clanId);
        if (url == null || url.isEmpty()) {
            // Fallback al webhook del servidor si el clan no tiene uno
            if (serverWebhookUrl != null && !serverWebhookUrl.isEmpty()) {
                sendWebhook(serverWebhookUrl, "[" + clanId + "] " + title, description, 0x5865F2);
            }
            return;
        }
        sendWebhook(url, title, description, 0x5865F2); // Color blurple
    }

    public void sendClanCreated(Team clan, String creatorName) {
        String title = "Nuevo clan creado";
        String description = "El clan **" + clan.getName() + "** fue creado por **" + creatorName + "**";
        sendServerNotification(title, description);
        sendClanNotification(clan.getId().toString(), "Clan creado", "Tu clan ha sido creado exitosamente.");
    }

    public void sendClanDisbanded(Team clan, String disbanderName) {
        String title = "Clan disuelto";
        String description = "El clan **" + clan.getName() + "** ha sido disuelto por **" + disbanderName + "**";
        sendServerNotification(title, description);
    }

    public void sendClanChat(String clanId, String clanName, String playerName, String message) {
        String title = "Chat de clan: " + clanName;
        String description = "**" + playerName + ":** " + message;
        sendClanNotification(clanId, title, description);
    }

    public void sendClanWarDeclared(String clanIdA, String clanIdB, String clanNameA, String clanNameB) {
        String title = "Guerra declarada";
        String description = "El clan **" + clanNameA + "** ha declarado guerra al clan **" + clanNameB + "**";
        sendServerNotification(title, description);
        sendClanNotification(clanIdA, "Guerra declarada", "Estás en guerra con **" + clanNameB + "**");
        sendClanNotification(clanIdB, "Guerra declarada", "El clan **" + clanNameA + "** te ha declarado la guerra");
    }

    private void sendWebhook(String url, String title, String description, int color) {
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
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() >= 400) {
                            plugin.getLogger().warning("Discord webhook falló: HTTP " + response.statusCode());
                        }
                    })
                    .exceptionally(ex -> {
                        plugin.getLogger().log(Level.WARNING, "Error enviando webhook de Discord", ex);
                        return null;
                    });
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Error construyendo webhook de Discord", e);
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
