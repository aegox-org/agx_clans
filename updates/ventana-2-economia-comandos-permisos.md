# Ventana 2 â€” EconomÃ­a, Comandos y Permisos (M5â€“M7)

## Decisiones tomadas

| MÃ³dulo | DecisiÃ³n | ImplementaciÃ³n |
|--------|----------|----------------|
| **M5 EconomÃ­a** | Vault si estÃ¡ instalado, sino interno | `TeamBank` con `hasVault()` y fallback a `internalBalances` |
| **M5 Impuestos** | Configurable | `teamTaxEnabled` + `teamTaxPercentage` en config.yml |
| **M5 LÃ­mites** | Configurable por nivel | `maxBalanceLevel1`, `maxBalanceLevel10` |
| **M6 Comandos** | Tab completion (`<tab>`) | `CommandFramework.onTabComplete` con filtrado |
| **M6 Costo/Cooldown** | Configurable | Preparado en `CommandFramework` (pendiente lÃ³gica completa) |
| **M6 Colores** | Hex, RGB, legacy | `ColorUtil.toMiniMessage` y `rgbToMiniMessage` |
| **M6 Aliases** | SÃ­, desde config.yml | `command.team` y `command.teama` en config.yml |
| **M7 Permisos** | `roles.yml` para roles de clan | `RoleManager` carga roles desde `roles.yml` |
| **M7 Externos** | LuckPerms y otros | `PermissionManager` preparado para integraciÃ³n externa |
| **M7 Herencia** | SÃ­, Owner hereda Admin | `PermissionManager.inheritsFrom()` por jerarquÃ­a |
| **M7 Nodos dinÃ¡micos** | SÃ­ | `AGX Clans.limit.<numero>` con regex |

## Archivos creados

- `AGX Clans/src/main/java/org/aegox/plugins/economy/bank/TeamBank.java`
- `AGX Clans/src/main/java/org/aegox/plugins/command/framework/CommandFramework.java`
- `AGX Clans/src/main/java/org/aegox/plugins/permissions/access/PermissionManager.java`

## Pendientes de implementaciÃ³n

- IntegraciÃ³n completa de PlaceholderAPI para placeholders de banco
- Costo real de comandos (deducir dinero del banco al ejecutar)
- Cooldown por jugador y comando almacenado en Redis/SQL
- InyecciÃ³n de permisos a LuckPerms vÃ­a API oficial

