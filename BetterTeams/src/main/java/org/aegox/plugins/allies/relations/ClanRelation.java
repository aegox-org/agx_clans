package org.aegox.plugins.allies.relations;

import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Representa la relación entre dos clanes.
 */
public class ClanRelation {

    private final UUID clanA;
    private final UUID clanB;
    private AllianceLevel allianceLevel;
    private boolean isEnemy;
    private long establishedAt;

    public ClanRelation(UUID clanA, UUID clanB) {
        this.clanA = clanA;
        this.clanB = clanB;
        this.allianceLevel = AllianceLevel.NONE;
        this.isEnemy = false;
        this.establishedAt = System.currentTimeMillis();
    }

    public UUID getClanA() {
        return clanA;
    }

    public UUID getClanB() {
        return clanB;
    }

    public AllianceLevel getAllianceLevel() {
        return allianceLevel;
    }

    public void setAllianceLevel(AllianceLevel allianceLevel) {
        this.allianceLevel = allianceLevel;
        this.establishedAt = System.currentTimeMillis();
    }

    public boolean isEnemy() {
        return isEnemy;
    }

    public void setEnemy(boolean enemy) {
        isEnemy = enemy;
    }

    public long getEstablishedAt() {
        return establishedAt;
    }

    public boolean isAllied() {
        return allianceLevel != AllianceLevel.NONE;
    }

    public boolean canWarAssist() {
        return allianceLevel == AllianceLevel.ADVANCED;
    }

    public boolean sharesChat() {
        return allianceLevel.isShareChat();
    }

    public Team getOtherClan(Team currentClan) {
        // Implementado en ClanRelationManager para evitar dependencia circular
        return null;
    }
}
