package org.aegox.plugins.storage.engine;

/**
 * Tipos de almacenamiento soportados por BetterTeams.
 * Default: SQLITE (archivo local).
 */
public enum StorageType {
    SQLITE("SQLITE"),
    MYSQL("MYSQL"),
    MARIADB("MARIADB"),
    POSTGRESQL("POSTGRESQL");

    private final String name;

    StorageType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static StorageType fromString(String value) {
        if (value == null) return SQLITE;
        try {
            return StorageType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return SQLITE;
        }
    }
}
