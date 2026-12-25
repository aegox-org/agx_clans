package org.aegox.plugins.core;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.aegox.plugins.core.Main;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

/**
 * Gestor de configuración del plugin.
 * Maneja config.yml, roles.yml y recarga en caliente.
 */
public class ConfigManager {

    private final Main plugin;
    private FileConfiguration config;
    private FileConfiguration rolesConfig;
    private File configFile;
    private File rolesFile;

    public ConfigManager(Main plugin) {
        this.plugin = plugin;
        this.configFile = new File(plugin.getDataFolder(), "config.yml");
        this.rolesFile = new File(plugin.getDataFolder(), "roles.yml");
        reload();
    }

    public void reload() {
        config = YamlConfiguration.loadConfiguration(configFile);
        rolesConfig = YamlConfiguration.loadConfiguration(rolesFile);

        // Cargar defaults desde el jar si faltan archivos
        if (!configFile.exists()) {
            plugin.saveResource("config.yml", false);
            config = YamlConfiguration.loadConfiguration(configFile);
        }
        if (!rolesFile.exists()) {
            plugin.saveResource("roles.yml", false);
            rolesConfig = YamlConfiguration.loadConfiguration(rolesFile);
        }
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public FileConfiguration getRolesConfig() {
        return rolesConfig;
    }

    public void saveConfig() {
        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "No se pudo guardar config.yml", e);
        }
    }

    public void saveRoles() {
        try {
            rolesConfig.save(rolesFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "No se pudo guardar roles.yml", e);
        }
    }
}
