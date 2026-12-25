package org.aegox.plugins.storage.engine;

import org.aegox.plugins.core.Main;
import org.bukkit.configuration.file.FileConfiguration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;

public class MySQLStorage implements TeamStorage {

    private final Connection connection;
    private final Main plugin;

    public MySQLStorage(FileConfiguration config) {
        this.plugin = Main.getPlugin();
        try {
            String host = config.getString("database.host", "localhost");
            int port = config.getInt("database.port", 3306);
            String database = config.getString("database.database", "betterteams");
            String user = config.getString("database.user", "root");
            String password = config.getString("database.password", "password");

            String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true", host, port, database);
            connection = DriverManager.getConnection(url, user, password);
            connection.setAutoCommit(true);
            initializeTables();
            plugin.getLogger().info("MySQL almacenamiento conectado: " + host + ":" + port);
        } catch (SQLException e) {
            throw new RuntimeException("Error conectando a MySQL", e);
        }
    }

    private void initializeTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS teams (
                    id VARCHAR(36) PRIMARY KEY,
                    name VARCHAR(64) NOT NULL UNIQUE,
                    tag VARCHAR(32),
                    description TEXT,
                    owner_uuid VARCHAR(36),
                    level INT DEFAULT 1,
                    score INT DEFAULT 0,
                    balance DOUBLE DEFAULT 0,
                    color VARCHAR(10) DEFAULT '6',
                    home_location TEXT,
                    created_at BIGINT DEFAULT 0,
                    disbanded TINYINT DEFAULT 0
                );
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS team_members (
                    team_id VARCHAR(36),
                    player_uuid VARCHAR(36),
                    rank VARCHAR(32) DEFAULT 'DEFAULT',
                    joined_at BIGINT DEFAULT 0,
                    PRIMARY KEY (team_id, player_uuid),
                    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE
                );
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS team_allies (
                    team_id VARCHAR(36),
                    ally_team_id VARCHAR(36),
                    status VARCHAR(32) DEFAULT 'ALLY',
                    PRIMARY KEY (team_id, ally_team_id),
                    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE
                );
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS team_warps (
                    team_id VARCHAR(36),
                    warp_name TEXT,
                    world TEXT,
                    min_x INTEGER,
                    min_y INTEGER,
                    min_z INTEGER,
                    max_x INTEGER,
                    max_y INTEGER,
                    max_z INTEGER,
                    password TEXT,
                    PRIMARY KEY (team_id, warp_name),
                    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE
                );
            """);
        }
    }

    @Override
    public Connection getConnection() { return connection; }

    @Override
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) connection.close();
    }
}
