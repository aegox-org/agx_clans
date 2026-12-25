package org.aegox.plugins.player.domain;

import org.aegox.plugins.core.Main;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Wrapper para acceso rápido a roles.yml.
 */
public class RolesConfig {

    private final Main plugin;
    private FileConfiguration config;

    public RolesConfig(Main plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        this.config = plugin.getConfigManager().getRolesConfig();
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public String getRoleDisplayName(String roleId) {
        return config.getString("roles." + roleId + ".display-name", roleId);
    }

    public int getRoleHierarchy(String roleId) {
        return config.getInt("roles." + roleId + ".hierarchy", 0);
    }
}
