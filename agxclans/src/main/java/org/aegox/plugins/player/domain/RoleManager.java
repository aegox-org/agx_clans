package org.aegox.plugins.player.domain;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.TeamRole;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Gestor de roles de equipo definidos en roles.yml.
 * Cada servidor puede crear sus propios roles con permisos personalizados.
 */
public class RoleManager {

    private final Main plugin;
    private final Map<String, TeamRole> roles = new HashMap<>();

    public RoleManager(Main plugin) {
        this.plugin = plugin;
        loadRoles();
    }

    private void loadRoles() {
        FileConfiguration rolesConfig = plugin.getConfigManager().getRolesConfig();
        Set<String> keys = rolesConfig.getConfigurationSection("roles").getKeys(false);

        for (String key : keys) {
            String path = "roles." + key;
            String displayName = rolesConfig.getString(path + ".display-name", key);
            int hierarchy = rolesConfig.getInt(path + ".hierarchy", 0);
            String colorStr = rolesConfig.getString(path + ".color", "DEFAULT");

            TeamRole.RoleColor color;
            try {
                color = TeamRole.RoleColor.valueOf(colorStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                color = TeamRole.RoleColor.DEFAULT;
            }

            TeamRole role = new TeamRole(key, displayName, hierarchy, color);

            rolesConfig.getStringList(path + ".permissions").stream()
                    .collect(Collectors.toSet())
                    .forEach(role::addPermission);
            rolesConfig.getStringList(path + ".permissions").forEach(role::addPermission);

            roles.put(key, role);
        }

        // Asegurar roles por defecto si no existen
        if (!roles.containsKey("DEFAULT")) {
            TeamRole def = new TeamRole("DEFAULT", "Miembro", 0, TeamRole.RoleColor.DEFAULT);
            def.addPermission("agxclans.chat");
            def.addPermission("agxclans.warp");
            roles.put("DEFAULT", def);
        }
        if (!roles.containsKey("ADMIN")) {
            TeamRole admin = new TeamRole("ADMIN", "Admin", 10, TeamRole.RoleColor.GOLD);
            admin.addPermission("agxclans.invite");
            admin.addPermission("agxclans.kick");
            admin.addPermission("agxclans.promote");
            admin.addPermission("agxclans.demote");
            roles.put("ADMIN", admin);
        }
        if (!roles.containsKey("OWNER")) {
            TeamRole owner = new TeamRole("OWNER", "Dueño", 100, TeamRole.RoleColor.RED);
            owner.addPermission("*");
            roles.put("OWNER", owner);
        }

        plugin.getLogger().info("Roles cargados: " + roles.size());
    }

    public TeamRole getRole(String roleId) {
        return roles.get(roleId);
    }

    public Map<String, TeamRole> getAllRoles() {
        return roles;
    }

    public boolean roleExists(String roleId) {
        return roles.containsKey(roleId);
    }
}
