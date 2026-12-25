package org.aegox.plugins.player.domain;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.TeamRole;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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

            TeamRole.ChatColor color;
            try {
                color = TeamRole.ChatColor.valueOf(colorStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                color = TeamRole.ChatColor.DEFAULT;
            }

            TeamRole role = new TeamRole(key, displayName, hierarchy, color);

            Set<String> perms = rolesConfig.getStringList(path + ".permissions").stream().toList().stream().toSet();
            // Simplificación: se lee la lista
            rolesConfig.getStringList(path + ".permissions").forEach(role::addPermission);

            roles.put(key, role);
        }

        // Asegurar roles por defecto si no existen
        if (!roles.containsKey("DEFAULT")) {
            TeamRole def = new TeamRole("DEFAULT", "Miembro", 0, TeamRole.ChatColor.DEFAULT);
            def.addPermission("betterteams.chat");
            def.addPermission("betterteams.warp");
            roles.put("DEFAULT", def);
        }
        if (!roles.containsKey("ADMIN")) {
            TeamRole admin = new TeamRole("ADMIN", "Admin", 10, TeamRole.ChatColor.GOLD);
            admin.addPermission("betterteams.invite");
            admin.addPermission("betterteams.kick");
            admin.addPermission("betterteams.promote");
            admin.addPermission("betterteams.demote");
            roles.put("ADMIN", admin);
        }
        if (!roles.containsKey("OWNER")) {
            TeamRole owner = new TeamRole("OWNER", "Dueño", 100, TeamRole.ChatColor.RED);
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
