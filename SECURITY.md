# SECURITY.md

# Política de seguridad de BetterTeams

MejorTeams es un plugin de código abierto para Minecraft (Spigot/Paper/Folia) que gestiona equipos (clans), economías de equipo, almacenamiento de datos (YAML/SQL), integraciones con otros plugins y un sistema de extensiones. Este documento describe nuestras prácticas de seguridad, cómo reportar vulnerabilidades y las consideraciones de seguridad para administradores de servidores y desarrolladores.

---

## Versiones soportadas

| Versión | Estado | Soporte de seguridad |
|---|---|---|
| 5.1.x (última: 5.1.9) | ✅ Soportada | Recibe parches de seguridad |
| 5.0.x | ⚠️ Parches críticos únicamente | Solo vulnerabilidades graves |
| 4.x y anteriores | ❌ No soportadas | Sin soporte de seguridad |

Se recomienda encarecidamente mantener el plugin actualizado a la última versión estable. El changelog (`CHANGELOG.md`) indica explícitamente las versiones que corrigen problemas de seguridad con advertencias como:

- `**PLEASE UPDATE IMMEDIATELY, THIS BUG HAS EXPLOITATION POTENTIAL**` (ej. 5.1.6)
- `**Duplication glitch fixed, please update ASAP!**` (ej. 5.1.4)

---

## Reportar una vulnerabilidad de seguridad

Si descubres una vulnerabilidad de seguridad en BetterTeams, **no la expongas públicamente** (no abras un issue público, no publiques en el Discord, no subas código de explotación a repositorios públicos).

### Cómo reportar

Envía un correo electrónico a:

**booksaw224@gmail.com**

Incluye la mayor cantidad posible de la siguiente información:

1. **Versión de BetterTeams** afectada (y versión de Minecraft / servidor: Spigot, Paper, Folia).
2. **Descripción detallada** de la vulnerabilidad y su impacto (ejecución remota, escalada de privilegios, duplicación de objetos, fuga de datos, etc.).
3. **Pasos para reproducir** el problema (comandos, configuración, plugins necesarios, estado del servidor).
4. **Prueba de concepto** (código, capturas, logs, payloads) si la tienes.
5. **Versiones de plugins relacionados** si la vulnerabilidad involucra una integración (Vault, WorldGuard, PlaceholderAPI, UltimateClaims, zKoth, LuckPerms, Discord, etc.).
6. **Tu información de contacto** (opcional, para darte crédito en el changelog).

### Qué esperar

- Recibirá una acuse de recibo en un plazo razonable.
- El equipo de seguridad revisará el reporte y lo clasificará por severidad.
- Se trabajará en un parche y se publicará en una nueva versión.
- Se te notificará antes de hacer pública la vulnerabilidad (divulgación coordinada).
- Se te acreditará en el changelog si así lo deseas.

---

## Consideraciones de seguridad para administradores de servidores

### 1. Almacenamiento de datos

BetterTeams ofrece dos modos de almacenamiento:

- **YAML** (por defecto): datos en `plugins/BetterTeams/teams.yml`. Adecuado para servidores pequeños. No requiere base de datos externa, pero el archivo contiene información de equipos (miembros, dinero, puntuación, warps, cofres reclamados).
- **SQL** (MySQL/MariaDB): recomendado para redes grandes. Configura la sección `database` en `config.yml`.

**Recomendaciones:**

- Si usas SQL, **no expongas el puerto de MySQL (3306) a internet**. Úsalo solo en red privada o localhost.
- Usa contraseñas seguras para el usuario de la base de datos (no dejes `password` por defecto).
- Restringe los permisos del usuario de la base de datos solo a las tablas necesarias.
- Realiza copias de seguridad periódicas de `teams.yml` o de la base de datos SQL.

### 2. Economía y Vault

BetterTeams se integra con **Vault** para el banco de equipo (`/team deposit`, `/team withdraw`, `/team bal`, `/teama money ...`).

**Recomendaciones:**

- Solo instala Vault si realmente necesitas la economía de equipos.
- Configura correctamente el plugin de economía (EssentialsX, PlayerPoints, etc.) detrás de Vault.
- Revisa los límites de balance por nivel de equipo en `config.yml` (`levels.l1.maxBal`, etc.) para evitar inflación económica.
- Usa el permiso `betterTeams.cost.bypass` con moderación (solo para operadores).

### 3. Permisos y comandos de administración

BetterTeams define decenas de nodos de permiso. Los comandos de administración (`/teama ...`) requieren `betterTeams.admin` (por defecto solo `op`).

**Recomendaciones:**

- **No otorgués `betterTeams.admin` a jugadores de confianza limitada.** Equivale a privilegios de operador sobre los equipos.
- Revisa `plugin.yml` para conocer todos los nodos de permiso antes de asignarlos.
- Usa nodos granulares si tu gestor de permisos lo permite (LuckPerms, etc.):
  - `betterTeams.admin.score.*` — modificar puntuaciones
  - `betterTeams.admin.money.*` — modificar balances
  - `betterTeams.admin.purge` — reiniciar puntuaciones de todos los equipos (irreversible)
  - `betterTeams.admin.disband` — dissolver equipos
  - `betterTeams.admin.chest.*` — gestionar reclamaciones de cofres
  - `betterTeams.admin.meta.*` — gestionar metadatos de equipos
- El nodo `betterTeams.admin.selector` permite el uso de `@a` y `@p` en ciertos comandos; ótelo a no ser que sea estrictamente necesario.

### 4. Ender Chest compartido (`/team echest`)

Cada equipo tiene un ender chest compartido. Al disolverse un equipo o expulsar a un jugador, el plugin cierra los inventarios abiertos de ese ender chest para evitar duplicación de objetos.

**Recomendaciones:**

- Mantén BetterTeams actualizado: versiones antiguas (antes de 5.1.4 y 5.1.6) tenían errores de duplicación (duplication glitches) en el ender chest.
- No otorgues `betterTeams.echest` a jugadores no confiables si sospechas de exploits de inventario en tu versión de servidor.

### 5. Claims de cofres (`/team chest claim`)

Los equipos pueden reclamar cofres físicos del mundo. Solo los miembros del equipo (y aliados, si `allowAllyChests: true`) pueden abrirlos.

**Recomendaciones:**

- Revisa `allowAllyChests` en `config.yml` si no quieres que aliados accedan a cofres reclamados.
- Usa `betterTeams.chest.bypass` (solo `op`) para permitir a administradores abrir cualquier cofre reclamado.
- Ten cuidado con la integración con **UltimateClaims**: si está activada, solo los owners pueden hacer claims.

### 6. Webhooks de Discord (extensión)

Si usas `discord-extension`, BetterTeams envía eventos de equipo a Discord (creación, disolución, abandono, renombre, chat de equipo, chat de aliados).

**Recomendaciones:**

- Usa una URL de webhook dedicada y no la compartas públicamente.
- Revisa qué eventos se envían para evitar filtración de información sensible del servidor.
- El contenido de los mensajes de chat de equipo puede incluirse en los webhooks.

### 7. PlaceholderAPI y filtración de datos

Los placeholders de BetterTeams (ej. `%betterteams_team%`, `%betterteams_money%`, `%betterteams_rank%`) pueden usarse en otros plugins.

**Recomendaciones:**

- No expongas placeholders de balance o puntuación en canales públicos si no quieres que esa información sea visible.
- Revisa qué plugins de tu servidor usan placeholders de BetterTeams.

### 8. Actualizaciones automáticas

Por defecto `checkUpdates: true` en `config.yml`. El plugin consulta SpigotMC para verificar si hay una versión nueva.

**Recomendaciones:**

- Mantén `checkUpdates: true` para recibir notificaciones de parches de seguridad.
- Si lo desactivas, revisa manualmente el changelog y SpigotMC periódicamente.

---

## Consideraciones de seguridad para desarrolladores

Si desarrollas extensiones o plugins que se integran con BetterTeams:

### 1. API pública

La API pública se encuentra en paquetes como:
- `com.booksaw.betterTeams.Team`
- `com.booksaw.betterTeams.TeamPlayer`
- `com.booksaw.betterTeams.team.TeamManager`
- `com.booksaw.betterTeams.extension.BetterTeamsExtension`

**Recomendaciones:**

- No accedas a campos privados ni a clases internas (`com.booksaw.betterTeams.team.storage.team.*`, `com.booksaw.betterTeams.util.*`) directamente; usa la API pública.
- Algunos métodos de `Team` están marcados `@Deprecated(forRemoval = true)`; no los uses en código nuevo.
- Verifica siempre que `Team.getTeam(uuid)` o `Team.getTeam(name)` no retorne `null` antes de operar sobre el equipo.

### 2. Eventos

BetterTeams lanza eventos personalizados (paquete `customEvents` y `customEvents.post`). Los plugins de terceros pueden cancelar eventos como `TeamNameChangeEvent`, `DisbandTeamEvent`, `PromotePlayerEvent`, etc.

**Recomendaciones:**

- Si escuchas eventos de BetterTeams, maneja el caso `event.isCancelled()`.
- No asumas que un cambio de nombre, disolución o promoción se completó sin verificar el evento post correspondiente.

### 3. Almacenamiento y concurrencia

El acceso a datos de equipos no es necesariamente thread-safe en todas las operaciones. Algunas operaciones se ejecutan de forma asíncrona (históricamente hubo problemas de race conditions en echest y SQL, corregidos en 5.1.7).

**Recomendaciones:**

- Opera sobre objetos `Team` y `TeamPlayer` principalmente desde el hilo principal del servidor (Bukkit main thread).
- Si usas almacenamiento SQL, ten en cuenta que las consultas pueden ser asíncronas; no asumas consistencia inmediata sin sincronización adecuada.

### 4. Extensiones

Las extensiones se cargan desde `plugins/BetterTeams/extensions/`. Implementan `BetterTeamsExtension` y se inicializan vía `ExtensionManager`.

**Recomendaciones:**

- Firmar los JARs de extensiones si es posible.
- No concedas permisos excesivos a extensiones de terceros no auditadas.
- Revisa el código de cualquier extensión antes de instalarla en un servidor de producción.

### 5. Dependencias y cadena de suministro

El proyecto usa Dependabot para actualizaciones semanales de dependencias Maven y GitHub Actions.

**Dependencias sensibles:**

- `org.spigotmc:spigot-api` — API de Minecraft
- `me.clip:placeholderapi` — placeholders
- `com.github.MilkBowl:VaultAPI` — economía y permisos
- `com.sk89q.worldguard:worldguard-bukkit` — regiones (excluye `paperlib` en el POM)
- `com.songoda:UltimateClaims` — claims (no disponible en Maven público, se agrega manualmente)

**Recomendaciones:**

- Revisa las actualizaciones de Dependabot antes de aceptarlas en entornos de producción.
- No agregues dependencias no verificadas al `pom.xml`.

---

## Historial de problemas de seguridad conocidos

Según `CHANGELOG.md`, se han corregido los siguientes problemas de seguridad o alto impacto:

| Versión | Problema | Severidad |
|---|---|---|
| 5.1.9 | Corrección de descrición de equipo que podía causar crash del servidor | Medio |
| 5.1.8 | Cierre forzado de ender chest al disolverse equipo | Medio |
| 5.1.7 | Protección contra interacción con ender chest sin equipo; race conditions en comandos | Alto |
| 5.1.6 | **UPDATE INMEDIATO** — ender chest no se cerraba al expulsar jugador (potencial de explotación) | Crítico |
| 5.1.5 | Pérdida de objetos en ender chest con SQL | Alto |
| 5.1.4 | **Glitch de duplicación en ender chest** — actualizar inmediatamente | Crítico |
| 5.1.2 | Vulnerabilidad en tipo de datos SQL que permitía aumentar balance del equipo incorrectamente | Alto |
| 5.1.0 | Exploit de inyección en MiniMessage (minimessages injection exploit) | Alto |
| 5.0.0 | Migración a sistema de extensiones; cambios rotos en la API | — |

Si ejecutas una versión anterior a 5.1.9, se recomienda actualizar lo antes posible.

---

## Contacto de seguridad

- **Correo:** booksaw224@gmail.com
- **Discord de soporte:** https://discord.gg/JF9DNs3 (usar solo para soporte general, no para reportar vulnerabilidades no públicas)
- **Issues públicos (solo NO vulnerabilidades):** https://github.com/booksaw/BetterTeams/issues

---

## Licencia y renuncia de responsabilidad

BetterTeams se distribuye bajo la **Licencia MIT**. El software se proporciona "tal cual", sin garantías de ningún tipo. Los mantenedores no se hacen responsables de daños derivados del uso del plugin, incluyendo pero no limitado a pérdida de objetos, dinero de equipos, puntuaciones o tiempo de inactividad del servidor.
