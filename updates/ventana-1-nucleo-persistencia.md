# Ventana 1 — Núcleo y Persistencia (M1–M4)

## Decisiones tomadas

| Módulo | Decisión | Implementación |
|--------|----------|----------------|
| **M1 Core** | Paquete `org.aegox.plugins.core` | `Main.java` con singleton, reload en caliente (`/teama reload`) sin reiniciar servidor |
| **M1 Config** | Auto-generar `config.yml` | `saveDefaultConfig()` + `saveResource` al iniciar |
| **M2 Team** | Clase en `org.aegox.plugins.team.domain` | `Team.java` dividida en clases pequeñas (`TeamManager`, `TeamRole`, `WarState`) |
| **M2 Guerra** | Sí, estados de guerra entre equipos | `WarState.ENEMY` además de ALLY y NEUTRAL |
| **M2 Niveles** | Escalonado por tramos | `LevelTier`: 1-10, 11-25, 26-50 con límites distintos |
| **M3 Roles** | `roles.yml` por servidor | Cada servidor define roles con permisos y jerarquía |
| **M3 Pérdida** | Al salir del clan se pierden roles | `TeamPlayer.resetOnLeave()` reinicia a DEFAULT |
| **M3 Títulos** | Dependiente de cada servidor | Configurable, se pierde al salir del equipo |
| **M4 Almacenamiento** | **SQLite por defecto** | `SQLiteStorage` como implementación por defecto |
| **M4 Otros DB** | MySQL, MariaDB, PostgreSQL | `MySQLStorage`, `MariaDBStorage` implementados |
| **M4 Cifrado** | Sí, datos sensibles | `encryptSensitiveData` + `encryptionKey` en config.yml |

## Archivos creados

- `BetterTeams/src/main/java/org/aegox/plugins/core/Main.java`
- `BetterTeams/src/main/java/org/aegox/plugins/core/ConfigManager.java`
- `BetterTeams/src/main/java/org/aegox/plugins/storage/engine/StorageType.java`
- `BetterTeams/src/main/java/org/aegox/plugins/storage/engine/TeamStorage.java`
- `BetterTeams/src/main/java/org/aegox/plugins/storage/engine/SQLiteStorage.java`
- `BetterTeams/src/main/java/org/aegox/plugins/storage/engine/MySQLStorage.java`
- `BetterTeams/src/main/java/org/aegox/plugins/storage/engine/MariaDBStorage.java`
- `BetterTeams/src/main/java/org/aegox/plugins/team/domain/Team.java`
- `BetterTeams/src/main/java/org/aegox/plugins/team/domain/TeamManager.java`
- `BetterTeams/src/main/java/org/aegox/plugins/team/domain/TeamRole.java`
- `BetterTeams/src/main/java/org/aegox/plugins/team/domain/WarState.java`
- `BetterTeams/src/main/java/org/aegox/plugins/player/domain/TeamPlayer.java`
- `BetterTeams/src/main/java/org/aegox/plugins/player/domain/RoleManager.java`
- `BetterTeams/src/main/java/org/aegox/plugins/player/domain/RolesConfig.java`

## Archivos de configuración

- `BetterTeams/src/main/resources/plugin.yml`
- `BetterTeams/src/main/resources/config.yml`
- `BetterTeams/src/main/resources/roles.yml`
- `BetterTeams/src/main/resources/messages.yml`

## Pendientes de implementación

- Esquema completo de tablas SQL para team_members, team_allies, team_warps
- Clave de cifrado y algoritmo (AES-256 recomendado)
- Migración automática de YAML a SQL y viceversa
