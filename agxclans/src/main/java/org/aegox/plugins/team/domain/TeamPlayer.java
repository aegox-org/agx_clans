package org.aegox.plugins.player.domain;

import org.aegox.plugins.team.domain.Team;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Jugador vinculado a un equipo.
 * Los roles se pierden al salir del equipo y se reinician al unirse a otro.
 */
public class TeamPlayer {

    private final UUID playerUUID;
    private String currentRank;
    private UUID teamId;
    private boolean teamChat = false;
    private boolean allyChat = false;
    private String title;
    private boolean anchored = false;

    public TeamPlayer(@NotNull OfflinePlayer player, @Nullable String rank) {
        Objects.requireNonNull(player, "player cannot be null");
        this.playerUUID = player.getUniqueId();
        this.currentRank = rank != null ? rank : "DEFAULT";
    }

    public TeamPlayer(@NotNull OfflinePlayer player) {
        this(player, "DEFAULT");
    }

    public UUID getPlayerUUID() { return playerUUID; }
    public String getCurrentRank() { return currentRank; }
    public void setCurrentRank(String currentRank) { this.currentRank = currentRank; }
    @Nullable public UUID getTeamId() { return teamId; }
    public void setTeamId(@Nullable UUID teamId) {
        this.teamId = teamId;
        if (teamId == null) {
            this.currentRank = "DEFAULT";
            this.title = "";
        }
    }
    public boolean isInTeamChat() { return teamChat; }
    public void setInTeamChat(boolean teamChat) { this.teamChat = teamChat; }
    public boolean isInAllyChat() { return allyChat; }
    public void setInAllyChat(boolean allyChat) { this.allyChat = allyChat; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public boolean isAnchored() { return anchor; }
    public void setAnchored(boolean anchor) { this.anchor = anchor; }

    public OfflinePlayer getPlayer() {
        return org.bukkit.Bukkit.getOfflinePlayer(playerUUID);
    }
    public Optional<Player> getOnlinePlayer() {
        return Optional.ofNullable(org.bukkit.Bukkit.getPlayer(playerUUID));
    }

    @Override
    public String toString() {
        if (title == null || title.isEmpty()) {
            return playerUUID + "," + currentRank;
        }
        return playerUUID + "," + currentRank + "," + title;
    }

    public String getPlayerPrefix() {
        return getPrefix(null);
    }
    @Deprecated
    public String getPrefix(ChatColor returnTo) {
        if (title == null || title.isEmpty()) {
            return currentRank + (returnTo != null ? returnTo : "");
        } else {
            return currentRank + title + " " + (returnTo != null ? returnTo : "");
        }
    }
    public boolean isOnline() { return getPlayer().isOnline(); }

    public void resetOnLeave() {
        this.teamId = null;
        this.currentRank = "DEFAULT";
        this.title = "";
        this.teamChat = false;
        this.allyChat = false;
        this.anchored = false;
    }
}
