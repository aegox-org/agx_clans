package org.aegox.plugins.extensions.api;

import org.aegox.plugins.core.Main;

/**
 * Interfaz para extensiones de AGX Clans.
 * Las extensiones se cargan desde plugins/AGX Clans/extensions/
 */
public interface AGXClansExtension {

    String getName();
    String getVersion();
    String getAuthor();

    void onEnable(Main plugin);
    void onDisable(Main plugin);
}
