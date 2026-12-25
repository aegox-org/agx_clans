package org.aegox.plugins.extensions.api;

import org.aegox.plugins.core.Main;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Interfaz para extensiones de BetterTeams / AGX Clans.
 * Las extensiones se cargan desde plugins/BetterTeams/extensions/
 */
public interface BetterTeamsExtension {

    String getName();
    String getVersion();
    String getAuthor();

    default String getDescription() {
        return "No description provided";
    }

    default String getRequiredVersion() {
        return "5.2.0";
    }

    default boolean isEnabled() {
        return true;
    }

    default java.util.Set<String> getPermissions() {
        return java.util.Collections.emptySet();
    }

    void onEnable(Main plugin);
    void onDisable(Main plugin);
}
