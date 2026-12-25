package org.aegox.plugins.levels.score;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;

import java.util.*;

/**
 * Gestor de niveles de equipo y puntuación.
 * Niveles escalonados: nivel 1-x = 1, x-z = 2, etc.
 * Soporta múltiples hogares por equipo según el nivel.
 */
public class LevelManager {

    private final Main plugin;
    private final List<LevelTier> tiers = new ArrayList<>();

    public LevelManager(Main plugin) {
        this.plugin = plugin;
        loadTiers();
    }

    private void loadTiers() {
        // Niveles por defecto si no hay config
        tiers.add(new LevelTier(1, 10, 5, 2, 2, 1));
        tiers.add(new LevelTier(11, 25, 10, 4, 4, 2));
        tiers.add(new LevelTier(26, 50, 20, 8, 8, 3));
    }

    public LevelTier getTierForLevel(int level) {
        for (LevelTier tier : tiers) {
            if (level >= tier.getMin() && level <= tier.getMax()) {
                return tier;
            }
        }
        return tiers.get(tiers.size() - 1);
    }

    public int getMemberLimit(int level) {
        return getTierForLevel(level).getMemberLimit();
    }

    public int getMaxWarps(int level) {
        return getTierForLevel(level).getMaxWarps();
    }

    public int getMaxChests(int level) {
        return getTierForLevel(level).getMaxChests();
    }

    /**
     * Obtiene el número máximo de hogares permitidos para un nivel dado.
     */
    public int getMaxHomes(int level) {
        return getTierForLevel(level).getMaxHomes();
    }

    public boolean canRankup(Team team, int scoreNeeded, double moneyNeeded) {
        if (team.getScore() < scoreNeeded) return false;
        if (team.getBalance() < moneyNeeded) return false;
        return true;
    }

    public void rankup(Team team) {
        team.setLevel(team.getLevel() + 1);
        plugin.getLogger().info("Equipo " + team.getName() + " subió al nivel " + team.getLevel());
    }

    public static class LevelTier {
        private final int min;
        private final int max;
        private final int memberLimit;
        private final int maxWarps;
        private final int maxChests;
        private final int maxHomes;

        public LevelTier(int min, int max, int memberLimit, int maxWarps, int maxChests, int maxHomes) {
            this.min = min;
            this.max = max;
            this.memberLimit = memberLimit;
            this.maxWarps = maxWarps;
            this.maxChests = maxChests;
            this.maxHomes = maxHomes;
        }

        public int getMin() { return min; }
        public int getMax() { return max; }
        public int getMemberLimit() { return memberLimit; }
        public int getMaxWarps() { return maxWarps; }
        public int getMaxChests() { return maxChests; }
        public int getMaxHomes() { return maxHomes; }
    }
}
