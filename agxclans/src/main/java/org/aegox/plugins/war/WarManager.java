package org.aegox.plugins.war;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor de guerras entre equipos.
 * Permite declarar guerras, acumular puntuación por muertes enemigas,
 * y declarar vencedores basándose en puntuación.
 */
public class WarManager {

    private final Main plugin;

    // teamId -> Set de teamIds enemigos
    private final Map<String, Set<String>> wars = new ConcurrentHashMap<>();
    // teamId -> score de guerra (puntos por muertes enemigas)
    private final Map<String, Integer> warScores = new ConcurrentHashMap<>();

    public WarManager(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Declara guerra entre dos equipos.
     * Retorna true si se declaró la guerra exitosamente.
     */
    public boolean declareWar(String teamAId, String teamBId) {
        if (teamAId.equals(teamBId)) return false;

        wars.computeIfAbsent(teamAId, k -> new HashSet<>()).add(teamBId);
        wars.computeIfAbsent(teamBId, k -> new HashSet<>()).add(teamAId);

        warScores.putIfAbsent(teamAId, 0);
        warScores.putIfAbsent(teamBId, 0);

        plugin.getLogger().info("Guerra declarada: " + teamAId + " vs " + teamBId);
        return true;
    }

    /**
     * Termina la guerra entre dos equipos.
     */
    public boolean endWar(String teamAId, String teamBId) {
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

    /**
     * Registra una muerte en guerra. El jugador killer mata a victim.
     * Si están en guerra, suman puntos al equipo del killer.
     */
    public void onKill(UUID killerUuid, UUID victimUuid) {
        if (killerUuid.equals(victimUuid)) return;

        Team killerTeam = plugin.getTeamManager().getPlayerTeam(killerUuid);
        Team victimTeam = plugin.getTeamManager().getPlayerTeam(victimUuid);

        if (killerTeam == null || victimTeam == null) return;
        if (killerTeam.getId().equals(victimTeam.getId())) return; // mismo equipo

        // Verificar si están en guerra
        if (!isWar(killerTeam.getId(), victimTeam.getId())) return;

        // Sumar puntuación al equipo asesino
        String killerTeamId = killerTeam.getId();
        warScores.put(killerTeamId, warScores.getOrDefault(killerTeamId, 0) + 1);

        plugin.getLogger().info("Puntuación de guerra: " + killerTeamId + " +1 (total: " + warScores.get(killerTeamId) + ")");
    }

    /**
     * Verifica si dos equipos están en guerra.
     */
    public boolean isWar(String teamAId, String teamBId) {
        if (teamAId.equals(teamBId)) return false;
        Set<String> allies = wars.get(teamAId);
        return allies != null && allies.contains(teamBId);
    }

    /**
     * Obtiene la puntuación de guerra de un equipo.
     */
    public int getWarScore(String teamId) {
        return warScores.getOrDefault(teamId, 0);
    }

    /**
     * Obtiene todos los enemigos de un equipo.
     */
    public Set<String> getEnemies(String teamId) {
        return wars.getOrDefault(teamId, Collections.emptySet());
    }

    /**
     * Obtiene el equipo ganador de una guerra (el con más puntuación).
     */
    public String getWinner(String teamAId, String teamBId) {
        int scoreA = warScores.getOrDefault(teamAId, 0);
        int scoreB = warScores.getOrDefault(teamBId, 0);
        if (scoreA > scoreB) return teamAId;
        if (scoreB > scoreA) return teamBId;
        return null; // Empate
    }
}
