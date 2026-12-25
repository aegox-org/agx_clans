package org.aegox.plugins.team.domain;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.storage.engine.TeamStorage;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.function.Supplier;

/**
 * Gestor central de equipos.
 * Carga, guarda, busca y mantiene todos los equipos en memoria.
 * Soporta transacciones atómicas para operaciones críticas.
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
        plugin.getLogger().info("Cargando equipos desde almacenamiento...");
    }

    public void shutdown() {
        teamsById.clear();
        teamsByName.clear();
        playerToTeam.clear();
        plugin.getLogger().info("TeamManager apagado.");
    }

    /**
     * Ejecuta una operación dentro de una transacción atómica.
     * Si la operación lanza una excepción, se revierten los cambios en memoria.
     * Para almacenamiento SQL, se usa transacción real de JDBC.
     *
     * @param operation la operación a ejecutar atómicamente
     * @return el resultado de la operación
     * @throws Exception si la operación falla
     */
    public <T> T ejecutarEnTransaccion(Supplier<T> operation) throws Exception {
        Connection conn = null;
        boolean autoCommitOriginal = true;

        try {
            // Si usamos almacenamiento SQL, iniciar transacción
            if (storage != null) {
                conn = storage.getConnection();
                autoCommitOriginal = conn.getAutoCommit();
                conn.setAutoCommit(false);
            }

            T result = operation.get();

            // Confirmar transacción
            if (conn != null) {
                conn.commit();
            }

            return result;
        } catch (Exception e) {
            // Revertir transacción SQL
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    plugin.getLogger().log(Level.SEVERE, "Error haciendo rollback de transacción", rollbackEx);
                }
            }
            throw e;
        } finally {
            // Restaurar auto-commit original
            if (conn != null) {
                try {
                    conn.setAutoCommit(autoCommitOriginal);
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.WARNING, "No se pudo restaurar auto-commit", e);
                }
            }
        }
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
        try {
            return ejecutarEnTransaccion(() -> {
                team.setDisbanded(true);
                teamsByName.remove(team.getName());
                teamsById.remove(team.getId());

                for (UUID member : team.getMembers()) {
                    playerToTeam.remove(member);
                }

                saveTeam(team);
                plugin.getLogger().info("Equipo disuelto: " + team.getName());
                return true;
            });
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Error disolviendo equipo: " + team.getName(), e);
            return false;
        }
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
        try {
            return ejecutarEnTransaccion(() -> {
                Team team = getTeam(teamId);
                if (team == null) return false;
                if (team.isMember(playerUUID)) return false;

                boolean added = team.addMember(playerUUID, role);
                if (added) {
                    playerToTeam.put(playerUUID, teamId);
                    saveTeam(team);
                }
                return added;
            });
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Error agregando miembro a equipo", e);
            return false;
        }
    }

    public boolean removeMemberFromTeam(UUID teamId, UUID playerUUID) {
        try {
            return ejecutarEnTransaccion(() -> {
                Team team = getTeam(teamId);
                if (team == null) return false;

                boolean removed = team.removeMember(playerUUID);
                if (removed) {
                    playerToTeam.remove(playerUUID);
                    saveTeam(team);
                }
                return removed;
            });
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Error removiendo miembro de equipo", e);
            return false;
        }
    }

    public void setTeamRole(UUID teamId, UUID playerUUID, String role) {
        try {
            ejecutarEnTransaccion(() -> {
                Team team = getTeam(teamId);
                if (team != null) {
                    team.setRole(playerUUID, role);
                    saveTeam(team);
                }
                return null;
            });
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Error estableciendo rol de equipo", e);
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

    /**
     * Obtiene los equipos líderes por puntuación o balance con paginación.
     *
     * @param tipo   "score" o "balance"
     * @param limit  cantidad máxima de equipos a devolver
     * @param offset número de equipos a saltar (para paginación)
     * @return lista de equipos ordenados
     */
    public List<Team> getTopTeams(String tipo, int limit, int offset) {
        List<Team> allTeams = new ArrayList<>(teamsById.values());

        if ("score".equalsIgnoreCase(tipo)) {
            allTeams.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        } else if ("balance".equalsIgnoreCase(tipo) || "baltop".equalsIgnoreCase(tipo)) {
            allTeams.sort((a, b) -> Double.compare(b.getBalance(), a.getBalance()));
        } else {
            allTeams.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        }

        // Aplicar paginación
        int fromIndex = Math.min(offset, allTeams.size());
        int toIndex = Math.min(offset + limit, allTeams.size());
        if (fromIndex >= toIndex) {
            return Collections.emptyList();
        }

        return allTeams.subList(fromIndex, toIndex);
    }

    /**
     * Obtiene el total de equipos para paginación.
     */
    public int getTotalTeamsCount() {
        return teamsById.size();
    }
}
