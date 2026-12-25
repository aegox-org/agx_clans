package org.aegox.plugins.extensions.discord;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Gestor de webhooks de Discord.
 * Permite enviar mensajes a un canal de Discord mediante un webhook URL.
 */
public class DiscordWebhookManager {

    private final HttpClient httpClient;
    private String webhookUrl;
    private boolean notifyJoin = true;
    private boolean notifyLeave = true;
    private boolean notifyCreate = true;
    private boolean notifyDisband = true;
    private boolean notifyAlly = true;
    private boolean notifyNeutral = true;

    public DiscordWebhookManager() {
        this.httpClient = HttpClient.newHttpClient();
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public boolean hasWebhook() {
        return webhookUrl != null && !webhookUrl.trim().isEmpty();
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

    /**
     * Envía un mensaje al webhook de Discord.
     */
    public void sendWebhook(String title, String description, int color) {
        if (!hasWebhook()) {
            return;
        }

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
                .uri(URI.create(webhookUrl))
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
    }

    /**
     * Envía notificación de equipo creado.
     */
    public void sendTeamCreated(String teamName, String ownerName, String tag) {
        String title = "🆕 Equipo creado";
        String description = String.format("El equipo **%s** (%s) fue creado por **%s**.", escapeMarkdown(teamName), escapeMarkdown(tag), escapeMarkdown(ownerName));
        sendWebhook(title, description, 0x00FF00); // Verde
    }

    /**
     * Envía notificación de equipo disuelto.
     */
    public void sendTeamDisbanded(String teamName, String disbanderName) {
        String title = "💥 Equipo disuelto";
        String description = String.format("El equipo **%s** fue disuelto por **%s**.", escapeMarkdown(teamName), escapeMarkdown(disbanderName));
        sendWebhook(title, description, 0xFF0000); // Rojo
    }

    /**
     * Envía notificación de jugador uniéndose a equipo.
     */
    public void sendPlayerJoinedTeam(String playerName, String teamName) {
        String title = "👋 Nuevo miembro";
        String description = String.format("**%s** se ha unido al equipo **%s**.", escapeMarkdown(playerName), escapeMarkdown(teamName));
        sendWebhook(title, description, 0x0099FF); // Azul
    }

    /**
     * Envía notificación de jugador dejando equipo.
     */
    public void sendPlayerLeftTeam(String playerName, String teamName) {
        String title = "👋 Miembro salió";
        String description = String.format("**%s** ha salido del equipo **%s**.", escapeMarkdown(playerName), escapeMarkdown(teamName));
        sendWebhook(title, description, 0xFFA500); // Naranja
    }

    /**
     * Envía notificación de alianza formada.
     */
    public void sendAllyFormed(String teamA, String teamB) {
        String title = "🤝 Nueva alianza";
        String description = String.format("Los equipos **%s** y **%s** ahora son aliados.", escapeMarkdown(teamA), escapeMarkdown(teamB));
        sendWebhook(title, description, 0x00AAFF);
    }

    /**
     * Envía notificación de alianza terminada.
     */
    public void sendAllyRemoved(String teamA, String teamB) {
        String title = "💔 Alianza terminada";
        String description = String.format("Los equipos **%s** y **%s** ya no son aliados.", escapeMarkdown(teamA), escapeMarkdown(teamB));
        sendWebhook(title, description, 0xFF0000);
    }

    /**
     * Escapa caracteres especiales para JSON.
     */
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Escapa markdown de Discord para evitar formato no deseado.
     */
    private String escapeMarkdown(String s) {
        if (s == null) return "";
        return s.replace("*", "\\*")
                .replace("_", "\\_")
                .replace("~", "\\~")
                .replace("|", "\\|")
                .replace("@", "\\@")
                .replace("`", "\\`");
    }
}
