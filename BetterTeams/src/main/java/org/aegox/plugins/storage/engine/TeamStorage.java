package org.aegox.plugins.storage.engine;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Interfaz de almacenamiento de equipos.
 * Implementaciones: SQLiteStorage, MySQLStorage, MariaDBStorage.
 */
public interface TeamStorage {

    Connection getConnection() throws SQLException;

    void close() throws SQLException;
}
