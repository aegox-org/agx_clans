# Ventana 2 — Economía, Comandos y Permisos (M5–M7)

## Decisiones tomadas

| Módulo | Decisión | Implementación |
|--------|----------|----------------|
| **M5 Economía** | Vault si está instalado, sino interno | `TeamBank` con `hasVault()` y fallback a `internalBalances` |
| **M5 Impuestos** | Configurable | `teamTaxEnabled` + `teamTaxPercentage` en config.yml |
| **M5 Límites** | Configurable por nivel | `maxBalanceLevel1`, `maxBalanceLevel10` |
| **M6 Comandos** | Tab completion (`<tab>`) | `CommandFramework.onTabComplete` con filtrado |
| **M6 Costo/Cooldown** | Configurable | Preparado en `CommandFramework` (pendiente lógica completa) |
| **M6 Colores** | Hex, RGB, legacy | `ColorUtil.toMiniMessage` y `rgbToMiniMessage` |
| **M6 Aliases** | Sí, desde config.yml | `command.team` y `command.teama` en config.yml |
| **M7 Permisos** | `roles.yml` para roles de clan | `RoleManager` carga roles desde `roles.yml` |
| **M7 Externos** | LuckPerms y otros | `PermissionManager` preparado para integración externa |
| **M7 Herencia** | Sí, Owner hereda Admin | `PermissionManager.inheritsFrom()` por jerarquía |
| **M7 Nodos dinámicos** | Sí | `betterteams.limit.<numero>` con regex |

## Archivos creados

- `BetterTeams/src/main/java/org/aegox/plugins/economy/bank/TeamBank.java`
- `BetterTeams/src/main/java/org/aegox/plugins/command/framework/CommandFramework.java`
- `BetterTeams/src/main/java/org/aegox/plugins/permissions/access/PermissionManager.java`

## Pendientes de implementación

- Integración completa de PlaceholderAPI para placeholders de banco
- Costo real de comandos (deducir dinero del banco al ejecutar)
- Cooldown por jugador y comando almacenado en Redis/SQL
- Inyección de permisos a LuckPerms vía API oficial
