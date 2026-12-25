package org.aegox.plugins.war;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WarManager {

    private final Main plugin;
    private final Map<UUID, Set<UUID>> wars = new ConcurrentHashMap<>();
    private final Map<String, Integer> warScores = new ConcurrentHashMap<>();

    public WarManager(Main plugin) {
        this.plugin = plugin;
    }

    public boolean declareWar(UUID teamAId, UUID teamBId) {
        if (teamAId.equals(teamBId)) return false;

        wars.computeIfAbsent(teamAId, k -> new HashSet<>()).add(teamBId);
        wars.computeIfAbsent(teamBId, k -> new HashSet<>()).add(teamAId);

        warScores.putIfAbsent(teamAId.toString(), 0);
        warScores.putIfAbsent(teamBId.toString(), 0);

        plugin.getLogger().info("Guerra declarada: " + teamAId + " vs " + teamBId);
        return true;
    }

    public boolean endWar(UUID teamAId, UUID teamBId) {
        Set<String> alliesA = wars.get(teamAId);
        Set<String> alliesB = wars.get(teamBId);
        if (alliesA == null || alliesB == null) return false;

        alliesA.remove(teamBId);
        alliesB.remove(teamAId);
        if (alliesA.isEmpty()) wars.remove(teamAId);
        if (alliesB.isEmpty()) wars.remove(teamBId);

        plugin.getLogger().info("Guerra terminada: " + teamAId + " vs " + teamBId);
        return true;
    }

    public void onKill(UUID killerUuid, UUID victimUuid) {
        if (killerUuid.equals(victimUuid)) return;

        Team killerTeam = plugin.getTeamManager().getPlayerTeam(killerUuid);
        Team victimTeam = plugin.getTeamManager().getPlayerTeam(victimUuid);

        if (killerTeam == null || victimTeam == null) return;
        if (killerTeam.getId().equals(victimTeam.getId())) return;

        if (!isWar(killerTeam.getId(), victimTeam.getId())) return;

        String killerTeamId = killerTeam.getId().toString();
        warScores.put(killerTeamId, warScores.getOrDefault(killerTeamId, 0) + 1);

        plugin.getLogger().info("Puntuación de guerra: " + killerTeamId + " +1 (total: " + warScores.get(killerTeamId) + ")");
    }

    public boolean isWar(UUID teamAId, UUID teamBId) {
        if (teamAId.equals(teamBId)) return false;
        Set<String> allies = wars.get(teamAId);
        return allies != null && allies.contains(teamBId);
    }

    public int getWarScore(UUID teamId) {
        return warScores.getOrDefault(teamId.toString(), 0);
    }

    public Set<UUID> getEnemies(UUID teamId) {
        Set<String> enemyIds = wars.get(teamId);
        if (enemyIds == null) return Collections.emptySet();
        Set<UUID> result = new HashSet<>();
        for (String id : enemyIds) {
            result.add(UUID.fromString(id));
        }
        return result;
    }

    public String getWinner(UUID teamAId, UUID teamBId) {
        int scoreA = warScores.getOrDefault(teamAId.toString(), 0);
        int scoreB = warScores.getOrDefault(teamBId.toString(), 0);
        if (scoreA > scoreB) return teamAId.toString();
        if (scoreB > scoreA) return teamBId.toString();
        return null;
    }
}
