# AGENTS.md

Este archivo brinda instrucciones a agentes de IA que trabajen sobre el repositorio **AGX Clans** (paquete `org.aegox.plugins`).

> Repositorio: `C:\Users\Hp 15-Fb3093\Documents\opencode-mc-proyects\agx-clans\AGX Clans\`  
> Proyecto: **AGX Clans** â€” Plugin de equipos/clanes para Minecraft  
> VersiÃ³n: **5.2.0**  
> Paquete base: **org.aegox.plugins**  
> Versiones de Minecraft soportadas: **1.19.x, 1.20.x, 1.21.x, 26.x.x**  
> Java mÃ­nimo: **21**  
> Sistema de construcciÃ³n: **Maven** (multimÃ³dulo)

---

## 1. Estructura de paquetes (22 mÃ³dulos)

```
org.aegox.plugins
â”œâ”€â”€ core                      (M1) - Main, ConfigManager, lifecycle, reload en caliente
â”œâ”€â”€ team.domain               (M2) - Team, TeamManager, TeamRole, WarState
â”œâ”€â”€ player.domain             (M3) - TeamPlayer, RoleManager, RolesConfig
â”œâ”€â”€ storage.engine            (M4) - StorageType, TeamStorage, SQLiteStorage, MySQLStorage, MariaDBStorage
â”œâ”€â”€ economy.bank              (M5) - TeamBank (Vault o interno, impuestos)
â”œâ”€â”€ command.framework         (M6) - CommandFramework, tab completion, aliases
â”œâ”€â”€ permissions.access        (M7) - PermissionManager, roles, nodos dinÃ¡micos
â”œâ”€â”€ chat.teamally             (M9) - TeamChat, chat de equipo y aliados
â”œâ”€â”€ home.anchor               (M11) - TeamHome, respawn, anclaje
â”œâ”€â”€ chest.claims              (M12) - ChestClaim, reclamaciÃ³n de cofres
â”œâ”€â”€ enderchest.shared         (M13) - SharedEnderChest, ender chest compartido
â”œâ”€â”€ levels.score              (M14) - LevelManager, niveles escalonados, puntuaciÃ³n
â”œâ”€â”€ extensions.api            (M16) - AGX ClansExtension, ExtensionManager
â”œâ”€â”€ localization              (M18) - MessageLoader, mensajes en espaÃ±ol, 30+ idiomas
â”œâ”€â”€ security.audit            (M19) - (pendiente) rate limiting, logs de auditorÃ­a
â”œâ”€â”€ testing.qa                (M20) - Pruebas JUnit 5 (TeamTest.java)
â”œâ”€â”€ build.dist                (M21) - pom.xml, Maven, GitHub Actions
â”œâ”€â”€ docs.ux                   (M22) - README.md, AGENTS.md, SECURITY.md, TEST.md
â”œâ”€â”€ util                      (Extra) - ColorUtil (hex/RGB), VersionCompat
â”œâ”€â”€ versions.compat           (Extra) - Soporte 1.19, 1.20, 1.21, 26.x
â”œâ”€â”€ events.listeners          (M8) - (pendiente) eventos de Bukkit
â”œâ”€â”€ warp.system               (M10) - (pendiente) warps con contraseÃ±a
â”œâ”€â”€ allies.relations          (M15) - (pendiente) aliados/neutralidad avanzada
â”œâ”€â”€ integrations              (M17) - (pendiente) PlaceholderAPI, Hologramas, Apollo, Discord
```

---

## 2. CÃ³mo compilar

Desde la raÃ­z del repositorio (`AGX Clans/`):

```bash
# Compilar todo
mvn clean verify

# Compilar solo el mÃ³dulo principal
mvn -pl AGX Clans clean verify

# Ejecutar pruebas
mvn test

# Generar JAR en server/plugins/
mvn -pl AGX Clans package
```

El JAR resultante se copia a: `server/plugins/AGX Clans.jar`

---

## 3. Archivos de configuraciÃ³n clave

| Archivo | Ruta | PropÃ³sito |
|---------|------|-----------|
| `plugin.yml` | `AGX Clans/src/main/resources/plugin.yml` | Comandos, permisos, dependencias suaves |
| `config.yml` | `AGX Clans/src/main/resources/config.yml` | Almacenamiento, economÃ­a, niveles, versiones |
| `roles.yml` | `AGX Clans/src/main/resources/roles.yml` | Roles de equipo por servidor con permisos |
| `messages.yml` | `AGX Clans/src/main/resources/messages.yml` | Mensajes en espaÃ±ol, PlaceholderAPI |

---

## 4. Reglas de cÃ³digo

- **Java 21** con Lombok (`@Getter`, `@Setter` cuando aplique)
- Paquete base: `org.aegox.plugins.<modulo>.<submodulo>`
- Pruebas en `src/test/java/org/aegox/plugins/...` con sufijo `Test`
- JUnit 5 + Mockito + AssertJ
- Colores: soporta legacy (`&c`), hex (`#RRGGBB`) y RGB vÃ­a `ColorUtil`

---

## 5. Archivos de updates

- `updates/ventana-1-nucleo-persistencia.md` â€” M1 a M4
- `updates/ventana-2-economia-comandos-permisos.md` â€” M5 a M7
- `updates/update (0x03rx)-2026-12-25.md` â€” Resumen general de la versiÃ³n 5.2.0

---

## 6. Pendientes (prÃ³ximas ventanas)

- M8: Eventos y listeners de Bukkit
- M10: Warps con contraseÃ±a
- M15: Aliados/neutralidad avanzada
- M17: Integraciones (PlaceholderAPI, Hologramas, Apollo, Discord)
- M19: Seguridad y auditorÃ­a (rate limiting, logs, cifrado)
- M21: CI/CD con GitHub Actions
- M22: DocumentaciÃ³n de usuario final y GUI

