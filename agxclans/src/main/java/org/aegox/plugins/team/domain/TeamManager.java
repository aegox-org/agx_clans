package org.aegox.plugins.team.domain;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.storage.engine.TeamStorage;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Gestor central de equipos.
 * Carga, guarda, busca y mantiene todos los equipos en memoria.
 */
public class TeamManager {

    private final Main plugin;
    private TeamStorage storage;
    private final Map<UUID, Team> teamsById = new ConcurrentHashMap<>();
    private final Map<String, Team> teamsByName = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> playerToTeam = new ConcurrentHashMap<>();

    public TeamManager(Main plugin) {
        this.plugin = plugin;
    }

    public void setStorage(TeamStorage storage) {
        this.storage = storage;
    }

    public void loadTeams() {
        // Implementación simplificada: en producción se leería de storage
        plugin.getLogger().info("Cargando equipos desde almacenamiento...");
    }

    public void shutdown() {
        teamsById.clear();
        teamsByName.clear();
        playerToTeam.clear();
        plugin.getLogger().info("TeamManager apagado.");
    }

    public Team createTeam(String name, UUID ownerUUID) {
        if (teamsByName.containsKey(name)) {
            return null;
        }

        UUID teamId = UUID.randomUUID();
        Team team = new Team(teamId, storage);
        team.setName(name);
        team.setTag(name.substring(0, Math.min(name.length(), 4)).toUpperCase());
        team.addMember(ownerUUID, "OWNER");
        team.setCreatedAt(System.currentTimeMillis());

        teamsById.put(teamId, team);
        teamsByName.put(name, team);
        playerToTeam.put(ownerUUID, teamId);

        // Persistir en storage
        saveTeam(team);

        plugin.getLogger().info("Equipo creado: " + name + " (ID: " + teamId + ")");
        return team;
    }

    public boolean disbandTeam(Team team) {
        team.setDisbanded(true);
        teamsByName.remove(team.getName());
        teamsById.remove(team.getId());

        for (UUID member : team.getMembers()) {
            playerToTeam.remove(member);
        }

        saveTeam(team);
        plugin.getLogger().info("Equipo disuelto: " + team.getName());
        return true;
    }

    @Nullable
    public Team getTeam(UUID teamId) {
        return teamsById.get(teamId);
    }

    @Nullable
    public Team getTeam(String name) {
        return teamsByName.get(name);
    }

    @Nullable
    public Team getPlayerTeam(UUID playerUUID) {
        UUID teamId = playerToTeam.get(playerUUID);
        if (teamId == null) return null;
        return teamsById.get(teamId);
    }

    public boolean addMemberToTeam(UUID teamId, UUID playerUUID, String role) {
        Team team = getTeam(teamId);
        if (team == null) return false;
        if (team.isMember(playerUUID)) return false;

        boolean added = team.addMember(playerUUID, role);
        if (added) {
            playerToTeam.put(playerUUID, teamId);
            saveTeam(team);
        }
        return added;
    }

    public boolean removeMemberFromTeam(UUID teamId, UUID playerUUID) {
        Team team = getTeam(teamId);
        if (team == null) return false;

        boolean removed = team.removeMember(playerUUID);
        if (removed) {
            playerToTeam.remove(playerUUID);
            saveTeam(team);
        }
        return removed;
    }

    public void setTeamRole(UUID teamId, UUID playerUUID, String role) {
        Team team = getTeam(teamId);
        if (team != null) {
            team.setRole(playerUUID, role);
            saveTeam(team);
        }
    }

    public Collection<Team> getAllTeams() {
        return Collections.unmodifiableCollection(teamsById.values());
    }

    public int getTeamCount() {
        return teamsById.size();
    }

    private void saveTeam(Team team) {
        // En producción, aquí se escribiría a storage
        if (storage == null) return;
        // Placeholder para persistencia real
    }

    public TeamStorage getStorage() {
        return storage;
    }
}
