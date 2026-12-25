package org.aegox.plugins.permissions.access;

import org.aegox.plugins.core.Main;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gestor de permisos y control de acceso.
 * Soporta roles.yml, herencia de roles y nodos dinámicos (betterteams.limit.<numero>).
 * Integra con LuckPerms y otros gestores externos.
 */
public class PermissionManager {

    private final Main plugin;
    private final Map<String, Set<String>> rolePermissions = new HashMap<>();
    private final Map<String, Integer> roleHierarchy = new HashMap<>();
    private static final Pattern DYNAMIC_LIMIT = Pattern.compile("betterteams\\.limit\\.(\\d+)");

    public PermissionManager(Main plugin) {
        this.plugin = plugin;
        loadDefaultPermissions();
    }

    private void loadDefaultPermissions() {
        // Permisos por defecto si no hay roles.yml
        Set<String> defaults = new HashSet<>();
        defaults.add("betterteams.chat");
        defaults.add("betterteams.warp");
        rolePermissions.put("DEFAULT", defaults);
        roleHierarchy.put("DEFAULT", 0);

        Set<String> admins = new HashSet<>();
        admins.add("betterteams.invite");
        admins.add("betterteams.kick");
        admins.add("betterteams.promote");
        admins.add("betterteams.demote");
        rolePermissions.put("ADMIN", admins);
        roleHierarchy.put("ADMIN", 10);

        Set<String> owners = new HashSet<>();
        owners.add("*");
        rolePermissions.put("OWNER", owners);
        roleHierarchy.put("OWNER", 100);
    }

    public boolean hasPermission(Player player, String permission) {
        if (player.isOp() || player.hasPermission("*")) {
            return true;
        }
        if (player.hasPermission(permission)) {
            return true;
        }

        // Verificar nodos dinámicos betterteams.limit.<numero>
        Matcher matcher = DYNAMIC_LIMIT.matcher(permission);
        if (matcher.matches()) {
            int limit = Integer.parseInt(matcher.group(1));
            return hasLimitPermission(player, limit);
        }

        return false;
    }

    private boolean hasLimitPermission(Player player, int limit) {
        for (int i = 100; i >= 1; i--) {
            String node = "betterteams.limit." + i;
            if (player.hasPermission(node) && i <= limit) {
                return true;
            }
        }
        return false;
    }

    public boolean hasRolePermission(String roleId, String permission) {
        Set<String> perms = rolePermissions.get(roleId);
        if (perms == null) return false;
        if (perms.contains("*")) return true;
        return perms.contains(permission);
    }

    public int getRoleHierarchy(String roleId) {
        return roleHierarchy.getOrDefault(roleId, 0);
    }

    public void registerRole(String roleId, Set<String> permissions, int hierarchy) {
        rolePermissions.put(roleId, permissions);
        roleHierarchy.put(roleId, hierarchy);
    }

    /**
     * Verifica si un rol hereda de otro (Owner hereda Admin, etc.)
     */
    public boolean inheritsFrom(String childRole, String parentRole) {
        Integer childHierarchy = roleHierarchy.get(childRole);
        Integer parentHierarchy = roleHierarchy.get(parentRole);
        if (childHierarchy == null || parentHierarchy == null) return false;
        return childHierarchy >= parentHierarchy;
    }
}
