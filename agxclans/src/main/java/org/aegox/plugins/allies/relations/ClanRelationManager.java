package org.aegox.plugins.allies.relations;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor de relaciones entre clanes.
 * Niveles de alianza, estados de guerra, solicitudes con expiración.
 */
public class ClanRelationManager {

    private final Main plugin;
    private final Map<String, ClanRelation> relations = new ConcurrentHashMap<>();
    private final Map<String, Long> allianceRequests = new ConcurrentHashMap<>(); // clave: "clanA:clanB", valor: expiración

    public ClanRelationManager(Main plugin) {
        this.plugin = plugin;
    }

    private String relationKey(UUID clanA, UUID clanB) {
        // Ordenar para que A-B y B-A sean la misma clave
        UUID a = clanA.compareTo(clanB) < 0 ? clanA : clanB;
        UUID b = clanA.compareTo(clanB) < 0 ? clanB : clanA;
        return a + ":" + b;
    }

    public ClanRelation getRelation(UUID clanA, UUID clanB) {
        return relations.get(relationKey(clanA, clanB));
    }

    public AllianceLevel getAllianceLevel(UUID clanA, UUID clanB) {
        ClanRelation rel = getRelation(clanA, clanB);
        return rel != null ? rel.getAllianceLevel() : AllianceLevel.NONE;
    }

    public boolean isEnemy(UUID clanA, UUID clanB) {
        ClanRelation rel = getRelation(clanA, clanB);
        return rel != null && rel.isEnemy();
    }

    public boolean isAllied(UUID clanA, UUID clanB) {
        ClanRelation rel = getRelation(clanA, clanB);
        return rel != null && rel.isAllied();
    }

    public void setAlliance(UUID clanA, UUID clanB, AllianceLevel level) {
        String key = relationKey(clanA, clanB);
        ClanRelation rel = relations.computeIfAbsent(key, k -> new ClanRelation(clanA, clanB));
        rel.setAllianceLevel(level);
        rel.setEnemy(false);
        if (plugin != null) {
            plugin.getLogger().info("Alianza establecida entre " + clanA + " y " + clanB + ": " + level.getLabel());
        }
    }

    public void declareWar(UUID clanA, UUID clanB) {
        String key = relationKey(clanA, clanB);
        ClanRelation rel = relations.computeIfAbsent(key, k -> new ClanRelation(clanA, clanB));
        rel.setEnemy(true);
        rel.setAllianceLevel(AllianceLevel.NONE);
        if (plugin != null) {
            plugin.getLogger().info("Guerra declarada entre " + clanA + " y " + clanB);
        }
    }

    public void endWar(UUID clanA, UUID clanB) {
        String key = relationKey(clanA, clanB);
        ClanRelation rel = relations.get(key);
        if (rel != null) {
            rel.setEnemy(false);
        }
    }

    public boolean requestAlliance(UUID fromClan, UUID toClan, long expiryMillis) {
        String key = relationKey(fromClan, toClan);
        long expiry = System.currentTimeMillis() + expiryMillis;
        allianceRequests.put(key, expiry);
        return true;
    }

    public boolean hasPendingRequest(UUID clanA, UUID clanB) {
        String key = relationKey(clanA, clanB);
        Long expiry = allianceRequests.get(key);
        return expiry != null && expiry > System.currentTimeMillis();
    }

    public void acceptAlliance(UUID clanA, UUID clanB, AllianceLevel level) {
        setAlliance(clanA, clanB, level);
        allianceRequests.remove(relationKey(clanA, clanB));
    }

    public void rejectAlliance(UUID clanA, UUID clanB) {
        allianceRequests.remove(relationKey(clanA, clanB));
    }

    public Collection<ClanRelation> getAllRelations() {
        return Collections.unmodifiableCollection(relations.values());
    }

    public List<UUID> getAllies(UUID clanId) {
        List<UUID> allies = new ArrayList<>();
        for (ClanRelation rel : relations.values()) {
            if (rel.getClanA().equals(clanId) && rel.isAllied()) {
                allies.add(rel.getClanB());
            } else if (rel.getClanB().equals(clanId) && rel.isAllied()) {
                allies.add(rel.getClanA());
            }
        }
        return allies;
    }

    public List<UUID> getEnemies(UUID clanId) {
        List<UUID> enemies = new ArrayList<>();
        for (ClanRelation rel : relations.values()) {
            if (rel.getClanA().equals(clanId) && rel.isEnemy()) {
                enemies.add(rel.getClanB());
            } else if (rel.getClanB().equals(clanId) && rel.isEnemy()) {
                enemies.add(rel.getClanA());
            }
        }
        return enemies;
    }

    public int getMaxAllies(int clanLevel) {
        // Escalonado por nivel
        if (clanLevel <= 10) return 3;
        if (clanLevel <= 25) return 5;
        if (clanLevel <= 50) return 8;
        return 10;
    }
}
