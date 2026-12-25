package org.aegox.plugins.storage.engine;

import org.aegox.plugins.core.Main;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.sql.*;
import java.util.logging.Level;

/**
 * Almacenamiento local SQLite (por defecto).
 * No requiere servidor de base de datos externo.
 */
public class SQLiteStorage implements TeamStorage {

    private final Connection connection;
    private final Main plugin;

    public SQLiteStorage(File dbFile) {
        this.plugin = Main.getPlugin();
        try {
            // Asegurar directorio
            dbFile.getParentFile().mkdirs();

            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
            connection = DriverManager.getConnection(url);
            connection.setAutoCommit(true);

            initializeTables();
            plugin.getLogger().info("SQLite almacenamiento inicializado: " + dbFile.getName());
        } catch (SQLException e) {
            throw new RuntimeException("Error inicializando SQLite", e);
        }
    }

    private void initializeTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS teams (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL UNIQUE,
                    tag TEXT,
                    description TEXT,
                    owner_uuid TEXT,
                    level INTEGER DEFAULT 1,
                    score INTEGER DEFAULT 0,
                    balance REAL DEFAULT 0,
                    color TEXT DEFAULT '6',
                    home_location TEXT,
                    created_at INTEGER DEFAULT 0,
                    disbanded INTEGER DEFAULT 0
                );
                """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS team_members (
                    team_id TEXT,
                    player_uuid TEXT,
                    role TEXT DEFAULT 'DEFAULT',
                    joined_at INTEGER DEFAULT 0,
                    PRIMARY KEY (team_id, player_uuid),
                    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE
                );
                """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS team_allies (
                    team_id TEXT,
                    ally_team_id TEXT,
                    status TEXT DEFAULT 'ALLY',
                    PRIMARY KEY (team_id, ally_team_id),
                    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE
                );
                """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS team_warps (
                    team_id TEXT,
                    warp_name TEXT,
                    world TEXT,
                    x REAL,
                    y REAL,
                    z REAL,
                    password TEXT,
                    PRIMARY KEY (team_id, warp_name),
                    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE
                );
                """);
        }
    }

    @Override
    public Connection getConnection() {
        return connection;
    }

    @Override
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
