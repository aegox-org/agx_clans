package org.aegox.plugins.player.domain;

import org.aegox.plugins.team.domain.Team;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Jugador vinculado a un equipo.
 * Los roles se pierden al salir del equipo y se reinician al unirse a otro.
 */
public class TeamPlayer {

    private final UUID playerUUID;
    private String currentRole;
    private UUID teamId;
    private boolean inTeamChat;
    private boolean inAllyChat;
    private String title;
    private boolean anchored;

    public TeamPlayer(@NotNull OfflinePlayer player) {
        this.playerUUID = player.getUniqueId();
        this.currentRole = "DEFAULT";
        this.teamId = null;
        this.inTeamChat = false;
        this.inAllyChat = false;
        this.title = "";
        this.anchored = false;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public String getCurrentRole() {
        return currentRole;
    }

    public void setCurrentRole(String currentRole) {
        this.currentRole = currentRole;
    }

    @Nullable
    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(@Nullable UUID teamId) {
        this.teamId = teamId;
        if (teamId == null) {
            this.currentRole = "DEFAULT";
            this.title = "";
        }
    }

    public boolean isInTeamChat() {
        return inTeamChat;
    }

    public void setInTeamChat(boolean inTeamChat) {
        this.inTeamChat = inTeamChat;
    }

    public boolean isInAllyChat() {
        return inAllyChat;
    }

    public void setInAllyChat(boolean inAllyChat) {
        this.inAllyChat = inAllyChat;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isAnchored() {
        return anchored;
    }

    public void setAnchored(boolean anchored) {
        this.anchored = anchored;
    }

    /**
     * Al salir del equipo, se pierden todos los roles y títulos.
     * Al unirse a otro equipo, se arranca de 0.
     */
    public void resetOnLeave() {
        this.teamId = null;
        this.currentRole = "DEFAULT";
        this.title = "";
        this.inTeamChat = false;
        this.inAllyChat = false;
        this.anchored = false;
    }
}
