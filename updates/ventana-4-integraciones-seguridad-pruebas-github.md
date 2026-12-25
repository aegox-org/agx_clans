# Ventana 4 — Integraciones, Seguridad, Pruebas, GitHub (M15–M22)

## Decisiones tomadas

| Módulo | Decisión | Implementación |
|--------|----------|----------------|
| **M15 Aliados** | Niveles de alianza: lv1 básica, lv2 avanzada (ayuda en guerra), neutral, enemigo | `AllianceLevel`, `ClanRelation`, `ClanRelationManager` |
| **M15 Solicitudes** | Sí, con expiración configurable | `ClanRelationManager.requestAlliance()` con TTL |
| **M15 Límite aliados** | Sí, escalonado por nivel | `ClanRelationManager.getMaxAllies(int level)` |
| **M15 Notificaciones** | Sí, chat/título/action bar | Preparado en listeners y webhooks |
| **M17 PlaceholderAPI** | Placeholders `%agx_clan_xxxxx%` | `ClanPlaceholders` extiende `PlaceholderExpansion` |
| **M17 Hologramas** | Sí, leaderboard de puntuación y balance | `ClanHologramManager` |
| **M17 Apollo** | Sí, marcadores de equipo Lunar Client | `ApolloIntegration` |
| **M17 Discord Webhooks** | 2 niveles: servidor oficial + clan propio | `DiscordWebhookManager` con `serverWebhookUrl` y `clanWebhookUrls` |
| **M19 Rate Limiting** | Sí, por jugador y comando | `RateLimiter` con ventana de 1 minuto |
| **M19 Logs de auditoría** | Sí, `logs/audit.log` | `AuditLogger` con eventos estructurados |
| **M19 Sanitización** | Sí, lista de palabras peligrosas | `InputSanitizer` con regex para nazi, sexo, porno, hack, exploit, etc. y variantes numéricas |
| **M19 Espera configurable** | Sí, para salir/unirse/crear clan | `SecurityManager` con cooldowns por UUID |
| **M19 Cifrado** | Sí, AES-256 | `encryptSensitiveData` + `encryptionKey` en config.yml |
| **M20 Pruebas** | Todo testeado punta a punta | Tests JUnit 5 + AssertJ para ClanRelationManager, InputSanitizer, RateLimiter, WarpManager, Team |
| **M20 Testcontainers SQL** | Sí | Preparado para MySQL/MariaDB en pruebas de integración |
| **M20 Cobertura** | 70-80% o más | JaCoCo configurado en pom.xml |
| **M21 GitHub Actions** | Sí, CI/CD | `maven-build.yml` y `validate-javadocs.yml` |
| **M21 Push directo** | Sí, releases en tags | GitHub Release automático al crear tag |
| **M21 Docker** | No | No se incluye Dockerfile |
| **M22 GUI** | Sí, menú interactivo | `ClanGUI` con `/clan gui` |
| **M22 Tab Completion** | Sí, avanzado | `CommandFramework.onTabComplete` con filtrado |
| **M22 README** | Sí, actualizado | README.md completo con todos los comandos `/clan` y `/aegoxclan` |

## Comandos Finales

- `/clan` — Comandos de jugador (create, join, leave, disband, info, warp, gui, echest, claim, etc.)
- `/aegoxclan` — Comandos de administrador (reload, purge, disband, score, money, echest)
- `/agxclan` — Alias alternativo de `/aegoxclan`

## Permisos

Prefijo: `org.aegox.plugin.clans.*`

## Archivos Creados/Actualizados en Ventana 4

### Java nuevos
- `allies/relations/AllianceLevel.java`
- `allies/relations/ClanRelation.java`
- `allies/relations/ClanRelationManager.java`
- `integrations/placeholder/ClanPlaceholders.java`
- `integrations/hologram/ClanHologramManager.java`
- `integrations/apollo/ApolloIntegration.java`
- `integrations/discord/DiscordWebhookManager.java`
- `security/audit/AuditLogger.java`
- `security/audit/RateLimiter.java`
- `security/audit/InputSanitizer.java`
- `security/audit/SecurityManager.java`
- `gui/ClanGUI.java`

### Test nuevos
- `test/allies/relations/ClanRelationManagerTest.java`
- `test/security/audit/InputSanitizerTest.java`
- `test/security/audit/RateLimiterTest.java`
- `test/warp/system/WarpManagerTest.java`

### GitHub Actions
- `.github/workflows/maven-build.yml`
- `.github/workflows/validate-javadocs.yml`

### Recursos actualizados
- `plugin.yml` — Permisos `org.aegox.plugin.clans.*`, comandos `/clan`, `/aegoxclan`, `/agxclan`
- `config.yml` — Secciones `warps`, `chestClaims`, `echest`, `discord`, `apollo`
- `README.md` — Documentación completa actualizada

### Java actualizados
- `core/Main.java` — Integración de M15, M17, M19, M22; getters para todos los managers
- `command/framework/CommandFramework.java` — Subcomandos `gui`, `echest`; tab completion avanzado

## Pendientes Post-Ventana 4

- Persistencia SQL real de warps, claims, ender chest (actualmente en memoria)
- Integración completa con WorldGuard API para claims
- PlaceholderAPI registro automático en `Main.onEnable()`
- Registro de hologramas Apollo en eventos de jugador
