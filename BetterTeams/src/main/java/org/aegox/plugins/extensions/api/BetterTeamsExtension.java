package org.aegox.plugins.extensions.api;

import org.aegox.plugins.core.Main;

/**
 * Interfaz para extensiones de BetterTeams.
 * Las extensiones se cargan desde plugins/BetterTeams/extensions/
 */
public interface BetterTeamsExtension {

    String getName();
    String getVersion();
    String getAuthor();

    void onEnable(Main plugin);
    void onDisable(Main plugin);
}
