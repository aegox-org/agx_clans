package org.aegox.plugins.extensions.api;

import org.aegox.plugins.core.Main;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/**
 * Gestor de extensiones de BetterTeams.
 */
public class ExtensionManager {

    private final Main plugin;
    private final File extensionsFolder;
    private final List<BetterTeamsExtension> extensions = new ArrayList<>();

    public ExtensionManager(Main plugin) {
        this.plugin = plugin;
        this.extensionsFolder = new File(plugin.getDataFolder(), "extensions");
        if (!extensionsFolder.exists()) {
            extensionsFolder.mkdirs();
        }
    }

    public void initializeExtensions() {
        plugin.getLogger().info("Buscando extensiones en: " + extensionsFolder.getAbsolutePath());
        // En producción, aquí se cargarían JARs de extensiones dinámicamente
    }

    public void unloadExtensions() {
        for (BetterTeamsExtension ext : extensions) {
            try {
                ext.onDisable(plugin);
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Error desactivando extensión: " + ext.getName(), e);
            }
        }
        extensions.clear();
    }

    public void registerExtension(BetterTeamsExtension extension) {
        extensions.add(extension);
        plugin.getLogger().info("Extensión registrada: " + extension.getName());
    }

    public List<BetterTeamsExtension> getExtensions() {
        return extensions;
    }
}
