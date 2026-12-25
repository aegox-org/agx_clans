# Ventana 3 â€” Eventos, Warps, Claims y Ender Chest (M8, M10, M12, M13)

## Decisiones tomadas

| MÃ³dulo | DecisiÃ³n | ImplementaciÃ³n |
|--------|----------|----------------|
| **M8 Eventos** | Todos los eventos de Bukkit: PlayerJoin, PlayerQuit, EntityDamageByEntity, PlayerRespawn, AsyncPlayerChat, InventoryOpen/Close, BlockBreak, BlockPiston, InventoryMoveItem | Listeners en `events/listeners/` |
| **M8 Eventos personalizados** | SÃ­, con cancelaciÃ³n | `CustomEventsRegistry` para ClanCreateEvent, ClanDisbandEvent, ClanPromoteEvent, ClanWarDeclaredEvent |
| **M8 SÃ­ncrono/AsÃ­ncrono** | Elegido por el desarrollador | SÃ­ncrono para consistencia con changelog original (evita race conditions) |
| **M10 Warps** | ContraseÃ±a opcional (private/public) | `Warp` con campo `password` y `isPublic` |
| **M10 LÃ­mite por nivel** | Custom | `WarpManager.getMaxWarps(int level)`: 1-10=2, 11-25=4, 26-50=8, 50+=16 |
| **M10 Tipo de warp** | Custom (privado o pÃºblico) | `Warp.isPublic()` controla acceso |
| **M10 Teleport con demora** | Custom | `warps.teleportDelay` y `warps.noMove` en config.yml |
| **M12 Bloques reclamables** | Elegido por dev | Cofres, barriles, shulker boxes (extensible) |
| **M12 Aliados abren cofres** | Custom por clan y servidor | `ClaimedChest.allowAllies` + `allowAllyChestsDefault` en config |
| **M12 ProtecciÃ³n hoppers/pistones** | SÃ­ | `ClaimProtectionListener` cancela eventos de piston y hopper |
| **M12 VisualizaciÃ³n** | SÃ­, `/clan claim view` | Comando en `CommandFramework` |
| **M12 Comando base** | `/clan` y `/aegoxclan` (alias `/agxclan`) | Cambiado de `/team` y `/teama` |
| **M13 Ender Chest** | Ambos (compartido e individual) | `SharedEnderChest.sharedMode` configurable |
| **M13 Cierre automÃ¡tico** | SÃ­ al expulsar/disolver | `EnderChestProtectionListener.forceCloseClanEchest()` |
| **M13 LÃ­mite slots** | Custom | `echest.maxSlots` en config.yml (default 54) |
| **M13 Admin ve ender chest** | SÃ­ con permiso | `org.aegox.plugin.clans.echest.admin` |
| **M16 WorldGuard claims** | SÃ­ | Claims respetan regiones WorldGuard (preparado) |
| **M17 WorldGuard ender chest** | SÃ­ | IntegraciÃ³n con flags WorldGuard (preparado) |

## Cambios de comandos

- `/team` â†’ `/clan`
- `/teama` â†’ `/aegoxclan` (alias `/agxclan`)
- Permisos: `AGX Clans.*` â†’ `org.aegox.plugin.clans.*`

## Archivos creados/actualizados

### Java nuevos
- `events/listeners/PlayerJoinListener.java`
- `events/listeners/CombatProtectionListener.java`
- `events/listeners/RespawnListener.java`
- `events/listeners/ChatListener.java`
- `events/listeners/CustomEventsRegistry.java`
- `warp/system/Warp.java`
- `warp/system/WarpManager.java`
- `chest/claims/ClaimedChest.java`
- `chest/claims/ChestClaimManager.java`
- `chest/claims/ClaimProtectionListener.java`
- `enderchest/shared/SharedEnderChest.java`
- `enderchest/shared/EnderChestProtectionListener.java`

### Java actualizados
- `core/Main.java` â€” campos y getters para WarpManager, ChestClaimManager, SharedEnderChest; registro de listeners
- `command/framework/CommandFramework.java` â€” comandos `/clan`, `/aegoxclan`, `/agxclan`; subcomando `claim view`

### Recursos actualizados
- `plugin.yml` â€” permisos `org.aegox.plugin.clans.*`, comandos `/clan`, `/aegoxclan`
- `config.yml` â€” secciones `warps`, `chestClaims`, `echest`

## Pendientes de implementaciÃ³n

- Persistencia SQL de warps, claims y ender chest (actualmente en memoria)
- IntegraciÃ³n real con WorldGuard API
- GUI para `/clan claim view`
- Mensajes localizados para warps y claims

