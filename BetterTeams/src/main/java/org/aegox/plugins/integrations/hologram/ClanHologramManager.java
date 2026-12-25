package org.aegox.plugins.integrations.hologram;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Gestor de hologramas de leaderboard de clanes.
 * Integra con HolographicDisplays y DecentHolograms.
 */
public class ClanHologramManager {

    private final Main plugin;
    private final List<ClanHologram> holograms = new ArrayList<>();

    public ClanHologramManager(Main plugin) {
        this.plugin = plugin;
    }

    public void createLeaderboardHologram(String id, org.bukkit.Location location, String type) {
        // type: "score" o "balance"
        ClanHologram holo = new ClanHologram(id, location, type);
        holograms.add(holo);
        updateHologram(holo);
        plugin.getLogger().info("Holograma creado: " + id + " en " + location.getWorld().getName());
    }

    public void updateHologram(ClanHologram holo) {
        List<Team> topTeams = getTopTeams(holo.getType(), 10);
        List<String> lines = new ArrayList<>();
        lines.add("§6§l=== " + (holo.getType().equals("score") ? "Top Puntuación" : "Top Balance") + " ===");
        int pos = 1;
        for (Team team : topTeams) {
            lines.add("§7" + pos + ". §b" + team.getName() + " §7- §e" +
                    (holo.getType().equals("score") ? team.getScore() : String.format("%.0f", team.getBalance())));
            pos++;
        }
        holo.setLines(lines);
    }

    private List<Team> getTopTeams(String type, int limit) {
        List<Team> teams = new ArrayList<>(plugin.getTeamManager().getAllTeams());
        if (type.equals("score")) {
            teams.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        } else {
            teams.sort((a, b) -> Double.compare(b.getBalance(), a.getBalance()));
        }
        return teams.stream().limit(limit).collect(Collectors.toList());
    }

    public void removeHologram(String id) {
        holograms.removeIf(h -> h.getId().equals(id));
    }

    public void updateAll() {
        for (ClanHologram holo : holograms) {
            updateHologram(holo);
        }
    }

    public static class ClanHologram {
        private final String id;
        private final org.bukkit.Location location;
        private final String type;
        private List<String> lines = new ArrayList<>();

        public ClanHologram(String id, org.bukkit.Location location, String type) {
            this.id = id;
            this.location = location;
            this.type = type;
        }

        public String getId() {
            return id;
        }

        public org.bukkit.Location getLocation() {
            return location;
        }

        public String getType() {
            return type;
        }

        public List<String> getLines() {
            return lines;
        }

        public void setLines(List<String> lines) {
            this.lines = lines;
        }
    }
}
