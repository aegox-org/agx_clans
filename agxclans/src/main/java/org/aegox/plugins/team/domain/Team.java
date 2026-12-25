package org.aegox.plugins.team.domain;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.storage.engine.TeamStorage;
import org.bukkit.Location;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Representa un equipo (clan) en AGX Clans.
 * Paquete: org.aegox.plugins.team.domain
 */
public class Team {

    private final UUID id;
    private String name;
    private String tag;
    private String description;
    private final Set<UUID> members = ConcurrentHashMap.newKeySet();
    private final Map<UUID, String> memberRoles = new ConcurrentHashMap<>();
    private final Set<UUID> allies = ConcurrentHashMap.newKeySet();
    private final Set<UUID> enemies = ConcurrentHashMap.newKeySet(); // estados de guerra
    private final Set<UUID> banned = ConcurrentHashMap.newKeySet();
    private final Set<UUID> invited = new HashSet<>();
    private Location home;
    private ChatColor color;
    private int level;
    private int score;
    private double balance;
    private int teamRank;
    private boolean pvp;
    private boolean anchored;
    private boolean disbanded;
    private long createdAt;

    private TeamStorage storage;

    public Team(UUID id, TeamStorage storage) {
        this.id = id;
        this.storage = storage;
        this.level = 1;
        this.color = ChatColor.GOLD;
        this.createdAt = System.currentTimeMillis();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isMember(UUID playerUUID) {
        return members.contains(playerUUID);
    }

    public boolean addMember(UUID playerUUID, String role) {
        if (members.contains(playerUUID)) return false;
        members.add(playerUUID);
        memberRoles.put(playerUUID, role != null ? role : "DEFAULT");
        return true;
    }

    public boolean removeMember(UUID playerUUID) {
        if (!members.contains(playerUUID)) return false;
        members.remove(playerUUID);
        memberRoles.remove(playerUUID);
        return true;
    }

    public String getRole(UUID playerUUID) {
        return memberRoles.getOrDefault(playerUUID, "DEFAULT");
    }

    public void setRole(UUID playerUUID, String role) {
        memberRoles.put(playerUUID, role);
    }

    public Set<UUID> getMembers() {
        return Collections.unmodifiableSet(members);
    }

    public Map<UUID, String> getMemberRoles() {
        return Collections.unmodifiableMap(memberRoles);
    }

    public boolean isAlly(UUID otherTeamId) {
        return allies.contains(otherTeamId);
    }

    public boolean isEnemy(UUID otherTeamId) {
        return enemies.contains(otherTeamId);
    }

    public void addAlly(UUID otherTeamId) {
        allies.add(otherTeamId);
        enemies.remove(otherTeamId);
    }

    public void removeAlly(UUID otherTeamId) {
        allies.remove(otherTeamId);
    }

    public void addEnemy(UUID otherTeamId) {
        enemies.add(otherTeamId);
        allies.remove(otherTeamId);
    }

    public void removeEnemy(UUID otherTeamId) {
        enemies.remove(otherTeamId);
    }

    public Set<UUID> getAllies() {
        return Collections.unmodifiableSet(allies);
    }

    public Set<UUID> getEnemies() {
        return Collections.unmodifiableSet(enemies);
    }

    public boolean isBanned(UUID playerUUID) {
        return banned.contains(playerUUID);
    }

    public void ban(UUID playerUUID) {
        banned.add(playerUUID);
        members.remove(playerUUID);
        memberRoles.remove(playerUUID);
    }

    public void unban(UUID playerUUID) {
        banned.remove(playerUUID);
    }

    public boolean isInvited(UUID playerUUID) {
        return invited.contains(playerUUID);
    }

    public void invite(UUID playerUUID) {
        invited.add(playerUUID);
    }

    public void revokeInvite(UUID playerUUID) {
        invited.remove(playerUUID);
    }

    public Location getHome() {
        return home;
    }

    public void setHome(Location home) {
        this.home = home;
    }

    public ChatColor getColor() {
        return color;
    }

    public void setColor(ChatColor color) {
        this.color = color;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public boolean isDisbanded() {
        return disbanded;
    }

    public void setDisbanded(boolean disbanded) {
        this.disbanded = disbanded;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public int getTeamRank() {
        return teamRank;
    }

    public void setTeamRank(int teamRank) {
        this.teamRank = teamRank;
    }

    public boolean isPvpEnabled() {
        return pvp;
    }

    public void setPvpEnabled(boolean pvp) {
        this.pvp = pvp;
    }

    public boolean isAnchored() {
        return anchored;
    }

    public void setAnchored(boolean anchored) {
        this.anchored = anchored;
    }

    public TeamStorage getStorage() {
        return storage;
    }

    public void setStorage(TeamStorage storage) {
        this.storage = storage;
    }

    /**
     * Calcula el límite de miembros según nivel escalonado.
     * Nivel 1-x = 1 miembro base, x-z = 2, etc. (configurable)
     */
    public int getMemberLimit() {
        if (level <= 10) return 5;
        if (level <= 25) return 10;
        if (level <= 50) return 20;
        return 50;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Team team = (Team) o;
        return id.equals(team.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
