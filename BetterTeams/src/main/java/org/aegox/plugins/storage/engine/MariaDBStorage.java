package org.aegox.plugins.storage.engine;

import org.aegox.plugins.core.Main;
import org.bukkit.configuration.file.FileConfiguration;

import java.sql.*;

/**
 * Almacenamiento MariaDB (compatible con MySQL).
 */
public class MariaDBStorage extends MySQLStorage {

    public MariaDBStorage(FileConfiguration config) {
        super(config);
        Main.getPlugin().getLogger().info("MariaDB almacenamiento conectado.");
    }
}
