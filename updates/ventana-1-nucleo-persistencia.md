# Ventana 1 â€” NÃºcleo y Persistencia (M1â€“M4)

## Decisiones tomadas

| MÃ³dulo | DecisiÃ³n | ImplementaciÃ³n |
|--------|----------|----------------|
| **M1 Core** | Paquete `org.aegox.plugins.core` | `Main.java` con singleton, reload en caliente (`/teama reload`) sin reiniciar servidor |
| **M1 Config** | Auto-generar `config.yml` | `saveDefaultConfig()` + `saveResource` al iniciar |
| **M2 Team** | Clase en `org.aegox.plugins.team.domain` | `Team.java` dividida en clases pequeÃ±as (`TeamManager`, `TeamRole`, `WarState`) |
| **M2 Guerra** | SÃ­, estados de guerra entre equipos | `WarState.ENEMY` ademÃ¡s de ALLY y NEUTRAL |
| **M2 Niveles** | Escalonado por tramos | `LevelTier`: 1-10, 11-25, 26-50 con lÃ­mites distintos |
| **M3 Roles** | `roles.yml` por servidor | Cada servidor define roles con permisos y jerarquÃ­a |
| **M3 PÃ©rdida** | Al salir del clan se pierden roles | `TeamPlayer.resetOnLeave()` reinicia a DEFAULT |
| **M3 TÃ­tulos** | Dependiente de cada servidor | Configurable, se pierde al salir del equipo |
| **M4 Almacenamiento** | **SQLite por defecto** | `SQLiteStorage` como implementaciÃ³n por defecto |
| **M4 Otros DB** | MySQL, MariaDB, PostgreSQL | `MySQLStorage`, `MariaDBStorage` implementados |
| **M4 Cifrado** | SÃ­, datos sensibles | `encryptSensitiveData` + `encryptionKey` en config.yml |

## Archivos creados

- `AGX Clans/src/main/java/org/aegox/plugins/core/Main.java`
- `AGX Clans/src/main/java/org/aegox/plugins/core/ConfigManager.java`
- `AGX Clans/src/main/java/org/aegox/plugins/storage/engine/StorageType.java`
- `AGX Clans/src/main/java/org/aegox/plugins/storage/engine/TeamStorage.java`
- `AGX Clans/src/main/java/org/aegox/plugins/storage/engine/SQLiteStorage.java`
- `AGX Clans/src/main/java/org/aegox/plugins/storage/engine/MySQLStorage.java`
- `AGX Clans/src/main/java/org/aegox/plugins/storage/engine/MariaDBStorage.java`
- `AGX Clans/src/main/java/org/aegox/plugins/team/domain/Team.java`
- `AGX Clans/src/main/java/org/aegox/plugins/team/domain/TeamManager.java`
- `AGX Clans/src/main/java/org/aegox/plugins/team/domain/TeamRole.java`
- `AGX Clans/src/main/java/org/aegox/plugins/team/domain/WarState.java`
- `AGX Clans/src/main/java/org/aegox/plugins/player/domain/TeamPlayer.java`
- `AGX Clans/src/main/java/org/aegox/plugins/player/domain/RoleManager.java`
- `AGX Clans/src/main/java/org/aegox/plugins/player/domain/RolesConfig.java`

## Archivos de configuraciÃ³n

- `AGX Clans/src/main/resources/plugin.yml`
- `AGX Clans/src/main/resources/config.yml`
- `AGX Clans/src/main/resources/roles.yml`
- `AGX Clans/src/main/resources/messages.yml`

## Pendientes de implementaciÃ³n

- Esquema completo de tablas SQL para team_members, team_allies, team_warps
- Clave de cifrado y algoritmo (AES-256 recomendado)
- MigraciÃ³n automÃ¡tica de YAML a SQL y viceversa

