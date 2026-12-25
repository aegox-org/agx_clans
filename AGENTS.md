# AGENTS.md - BetterTeams (agx-clans)

Este archivo brinda instrucciones a agentes de IA que trabajen sobre el repositorio **BetterTeams** (paquete `org.aegox.plugins`).

> Repositorio: `C:\Users\Hp 15-Fb3093\OneDrive\Documents\opencode-mc-proyects\agx-clans\BetterTeams`  
> Proyecto: **BetterTeams** (agx-clans) — Plugin de equipos/clanes para Minecraft  
> Versión: **5.3.0**  
> Paquete base: **org.aegox.plugins**  
> Versiones de Minecraft soportadas: **1.19.x, 1.20.x, 1.21.x, 26.x.x**  
> Java mínimo: **21**  
> Sistema de construcción: **Maven** (multimódulo)

---

## Estructura de paquetes (22+ módulos)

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
├── extensions.api            (M16) - BetterTeamsExtension, ExtensionManager, ExtensionInfo
├── localization              (M18) - MessageLoader, mensajes en español, 30+ idiomas
├── security.audit            (M19) - AuditLogger, RateLimiter, InputSanitizer, SecurityManager
├── testing.qa                (M20) - Pruebas JUnit 5
├── build.dist                (M21) - pom.xml, Maven, GitHub Actions
├── docs.ux                   (M22) - README.md, AGENTS.md, SECURITY.md, TEST.md
├── util                      - ColorUtil, VersionCompat
├── versions.compat           - Soporte 1.19, 1.20, 1.21, 26.x
├── events.listeners          - Eventos de Bukkit
├── gui                       - Interfaz gráfica de usuario
└── utils                     - Utilidades generales
```

## Cómo compilar

Desde la raíz del repositorio (`BetterTeams/`):

```bash
# Compilar todo
mvn clean verify

# Compilar solo el módulo principal
mvn -pl agxclans clean verify

# Ejecutar pruebas
mvn test

# Generar JAR
mvn -pl agxclans package
```

El JAR resultante se genera en `agxclans/target/AgxClans-5.3.0.jar` y se copia a `server/plugins/`.

## Archivos de configuración

| Archivo | Ruta | Propósito |
|---------|------|-----------|
| `plugin.yml` | `agxclans/src/main/resources/plugin.yml` | Comandos, permisos, dependencias suaves |
| `config.yml` | `agxclans/src/main/resources/config.yml` | Almacenamiento, economía, niveles, versiones |
| `roles.yml` | `agxclans/src/main/resources/roles.yml` | Roles de equipo con permisos |
| `messages.yml` | `agxclans/src/main/resources/messages.yml` | Mensajes en español, multidioma |

## Reglas de código

- **Java 21** con Lombok (`@Getter`, `@Setter`)
- Paquete base: `org.aegox.plugins.<modulo>.<submodulo>`
- Pruebas en `src/test/java/org/aegox/plugins/...` con sufijo `Test`
- JUnit 5 + Mockito + AssertJ
- Colores: soporta legacy (`&c`), hex (`#RRGGBB`) y RGB

## Archivos de updates

- `updates/ventana-1-nucleo-persistencia.md` — M1 a M4
- `updates/ventana-2-economia-comandos-permisos.md` — M5 a M7
- `updates/ventana-3-eventos-warps-claims-enderchest.md` — M8 a M13
- `updates/update (0x03rx)-2026-12-25.md` — Resumen versión 5.2.0

## Comandos del plugin

| Comando | Descripción |
|---------|-------------|
| `/team create <nombre> [tag]` | Crear un nuevo equipo |
| `/team join <equipo>` | Unirse a un equipo |
| `/team leave` | Abandonar el equipo |
| `/team disband` | Disolver el equipo |
| `/team info` | Información del equipo |
| `/team name <nombre>` | Cambiar nombre del equipo |
| `/team tag <tag>` | Establecer etiqueta |
| `/team color <color>` | Cambiar color del equipo |
| `/team home` | Teletransportar al hogar |
| `/team sethome` | Establecer hogar |
| `/team warp <nombre>` | Teletransportar a un warp |
| `/team warps` | Lista de warps |
| `/team echest` | Ender chest compartido |
| `/team bal` | Balance del equipo |
| `/team top` | Leaderboard por puntuación |
| `/team rank` | Rango del equipo |
| `/team list` | Lista de equipos |
| `/team ally <equipo>` | Alianza con otro equipo |
| `/team neutral <equipo>` | Romper alianza |
| `/team pvp` | PvP interno del equipo |
| `/team gui` | Abrir GUI de menú |
| `/teama reload` | Recargar configuración (admin) |
| `/teama purge` | Reiniciar puntuaciones (admin) |

## Permisos

Prefijo: `betterteams.*`

- `betterteams.standard` — Acceso básico al sistema (default: true)
- `betterteams.admin` — Acceso a comandos de admin (default: op)
- `betterteams.cooldown.bypass` — Saltar enfriamientos (default: op)
- `betterteams.limit.<numero>` — Límite de tamaño de equipo (default: false)

## Extensiones

El sistema de extensiones permite cargar JARs desde `plugins/BetterTeams/extensions/`.

Extensiones incluidas:
- **discord-extension**: Notificaciones de Discord vía webhook

## Cómo contribuir

1. Fork del repositorio
2. Crea una rama descriptiva
3. Implementa cambios
4. Ejecuta `mvn test` para verificar
5. Envía un Pull Request

## Licencia

MIT License
