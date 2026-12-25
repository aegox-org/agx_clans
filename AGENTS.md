# AGENTS.md

Este archivo brinda instrucciones a agentes de IA que trabajen sobre el repositorio **BetterTeams** (paquete `org.aegox.plugins`).

> Repositorio: `C:\Users\Hp 15-Fb3093\Documents\opencode-mc-proyects\agx-clans\BetterTeams\`  
> Proyecto: **BetterTeams** — Plugin de equipos/clanes para Minecraft  
> Versión: **5.2.0**  
> Paquete base: **org.aegox.plugins**  
> Versiones de Minecraft soportadas: **1.19.x, 1.20.x, 1.21.x, 26.x.x**  
> Java mínimo: **21**  
> Sistema de construcción: **Maven** (multimódulo)

---

## 1. Estructura de paquetes (22 módulos)

```
org.aegox.plugins
├── core                      (M1) - Main, ConfigManager, lifecycle, reload en caliente
├── team.domain               (M2) - Team, TeamManager, TeamRole, WarState
├── player.domain             (M3) - TeamPlayer, RoleManager, RolesConfig
├── storage.engine            (M4) - StorageType, TeamStorage, SQLiteStorage, MySQLStorage, MariaDBStorage
├── economy.bank              (M5) - TeamBank (Vault o interno, impuestos)
├── command.framework         (M6) - CommandFramework, tab completion, aliases
├── permissions.access        (M7) - PermissionManager, roles, nodos dinámicos
├── chat.teamally             (M9) - TeamChat, chat de equipo y aliados
├── home.anchor               (M11) - TeamHome, respawn, anclaje
├── chest.claims              (M12) - ChestClaim, reclamación de cofres
├── enderchest.shared         (M13) - SharedEnderChest, ender chest compartido
├── levels.score              (M14) - LevelManager, niveles escalonados, puntuación
├── extensions.api            (M16) - BetterTeamsExtension, ExtensionManager
├── localization              (M18) - MessageLoader, mensajes en español, 30+ idiomas
├── security.audit            (M19) - (pendiente) rate limiting, logs de auditoría
├── testing.qa                (M20) - Pruebas JUnit 5 (TeamTest.java)
├── build.dist                (M21) - pom.xml, Maven, GitHub Actions
├── docs.ux                   (M22) - README.md, AGENTS.md, SECURITY.md, TEST.md
├── util                      (Extra) - ColorUtil (hex/RGB), VersionCompat
├── versions.compat           (Extra) - Soporte 1.19, 1.20, 1.21, 26.x
├── events.listeners          (M8) - (pendiente) eventos de Bukkit
├── warp.system               (M10) - (pendiente) warps con contraseña
├── allies.relations          (M15) - (pendiente) aliados/neutralidad avanzada
├── integrations              (M17) - (pendiente) PlaceholderAPI, Hologramas, Apollo, Discord
```

---

## 2. Cómo compilar

Desde la raíz del repositorio (`BetterTeams/`):

```bash
# Compilar todo
mvn clean verify

# Compilar solo el módulo principal
mvn -pl BetterTeams clean verify

# Ejecutar pruebas
mvn test

# Generar JAR en server/plugins/
mvn -pl BetterTeams package
```

El JAR resultante se copia a: `server/plugins/BetterTeams.jar`

---

## 3. Archivos de configuración clave

| Archivo | Ruta | Propósito |
|---------|------|-----------|
| `plugin.yml` | `BetterTeams/src/main/resources/plugin.yml` | Comandos, permisos, dependencias suaves |
| `config.yml` | `BetterTeams/src/main/resources/config.yml` | Almacenamiento, economía, niveles, versiones |
| `roles.yml` | `BetterTeams/src/main/resources/roles.yml` | Roles de equipo por servidor con permisos |
| `messages.yml` | `BetterTeams/src/main/resources/messages.yml` | Mensajes en español, PlaceholderAPI |

---

## 4. Reglas de código

- **Java 21** con Lombok (`@Getter`, `@Setter` cuando aplique)
- Paquete base: `org.aegox.plugins.<modulo>.<submodulo>`
- Pruebas en `src/test/java/org/aegox/plugins/...` con sufijo `Test`
- JUnit 5 + Mockito + AssertJ
- Colores: soporta legacy (`&c`), hex (`#RRGGBB`) y RGB vía `ColorUtil`

---

## 5. Archivos de updates

- `updates/ventana-1-nucleo-persistencia.md` — M1 a M4
- `updates/ventana-2-economia-comandos-permisos.md` — M5 a M7
- `updates/update (0x03rx)-2026-12-25.md` — Resumen general de la versión 5.2.0

---

## 6. Pendientes (próximas ventanas)

- M8: Eventos y listeners de Bukkit
- M10: Warps con contraseña
- M15: Aliados/neutralidad avanzada
- M17: Integraciones (PlaceholderAPI, Hologramas, Apollo, Discord)
- M19: Seguridad y auditoría (rate limiting, logs, cifrado)
- M21: CI/CD con GitHub Actions
- M22: Documentación de usuario final y GUI
