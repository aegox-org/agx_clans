# SECURITY.md

# PolÃ­tica de seguridad de AGX Clans

MejorTeams es un plugin de cÃ³digo abierto para Minecraft (Spigot/Paper/Folia) que gestiona equipos (clans), economÃ­as de equipo, almacenamiento de datos (YAML/SQL), integraciones con otros plugins y un sistema de extensiones. Este documento describe nuestras prÃ¡cticas de seguridad, cÃ³mo reportar vulnerabilidades y las consideraciones de seguridad para administradores de servidores y desarrolladores.

---

## Versiones soportadas

| VersiÃ³n | Estado | Soporte de seguridad |
|---|---|---|
| 5.1.x (Ãºltima: 5.1.9) | âœ… Soportada | Recibe parches de seguridad |
| 5.0.x | âš ï¸ Parches crÃ­ticos Ãºnicamente | Solo vulnerabilidades graves |
| 4.x y anteriores | âŒ No soportadas | Sin soporte de seguridad |

Se recomienda encarecidamente mantener el plugin actualizado a la Ãºltima versiÃ³n estable. El changelog (`CHANGELOG.md`) indica explÃ­citamente las versiones que corrigen problemas de seguridad con advertencias como:

- `**PLEASE UPDATE IMMEDIATELY, THIS BUG HAS EXPLOITATION POTENTIAL**` (ej. 5.1.6)
- `**Duplication glitch fixed, please update ASAP!**` (ej. 5.1.4)

---

## Reportar una vulnerabilidad de seguridad

Si descubres una vulnerabilidad de seguridad en AGX Clans, **no la expongas pÃºblicamente** (no abras un issue pÃºblico, no publiques en el Discord, no subas cÃ³digo de explotaciÃ³n a repositorios pÃºblicos).

### CÃ³mo reportar

EnvÃ­a un correo electrÃ³nico a:

**booksaw224@gmail.com**

Incluye la mayor cantidad posible de la siguiente informaciÃ³n:

1. **VersiÃ³n de AGX Clans** afectada (y versiÃ³n de Minecraft / servidor: Spigot, Paper, Folia).
2. **DescripciÃ³n detallada** de la vulnerabilidad y su impacto (ejecuciÃ³n remota, escalada de privilegios, duplicaciÃ³n de objetos, fuga de datos, etc.).
3. **Pasos para reproducir** el problema (comandos, configuraciÃ³n, plugins necesarios, estado del servidor).
4. **Prueba de concepto** (cÃ³digo, capturas, logs, payloads) si la tienes.
5. **Versiones de plugins relacionados** si la vulnerabilidad involucra una integraciÃ³n (Vault, WorldGuard, PlaceholderAPI, UltimateClaims, zKoth, LuckPerms, Discord, etc.).
6. **Tu informaciÃ³n de contacto** (opcional, para darte crÃ©dito en el changelog).

### QuÃ© esperar

- RecibirÃ¡ una acuse de recibo en un plazo razonable.
- El equipo de seguridad revisarÃ¡ el reporte y lo clasificarÃ¡ por severidad.
- Se trabajarÃ¡ en un parche y se publicarÃ¡ en una nueva versiÃ³n.
- Se te notificarÃ¡ antes de hacer pÃºblica la vulnerabilidad (divulgaciÃ³n coordinada).
- Se te acreditarÃ¡ en el changelog si asÃ­ lo deseas.

---

## Consideraciones de seguridad para administradores de servidores

### 1. Almacenamiento de datos

AGX Clans ofrece dos modos de almacenamiento:

- **YAML** (por defecto): datos en `plugins/AGX Clans/teams.yml`. Adecuado para servidores pequeÃ±os. No requiere base de datos externa, pero el archivo contiene informaciÃ³n de equipos (miembros, dinero, puntuaciÃ³n, warps, cofres reclamados).
- **SQL** (MySQL/MariaDB): recomendado para redes grandes. Configura la secciÃ³n `database` en `config.yml`.

**Recomendaciones:**

- Si usas SQL, **no expongas el puerto de MySQL (3306) a internet**. Ãšsalo solo en red privada o localhost.
- Usa contraseÃ±as seguras para el usuario de la base de datos (no dejes `password` por defecto).
- Restringe los permisos del usuario de la base de datos solo a las tablas necesarias.
- Realiza copias de seguridad periÃ³dicas de `teams.yml` o de la base de datos SQL.

### 2. EconomÃ­a y Vault

AGX Clans se integra con **Vault** para el banco de equipo (`/team deposit`, `/team withdraw`, `/team bal`, `/teama money ...`).

**Recomendaciones:**

- Solo instala Vault si realmente necesitas la economÃ­a de equipos.
- Configura correctamente el plugin de economÃ­a (EssentialsX, PlayerPoints, etc.) detrÃ¡s de Vault.
- Revisa los lÃ­mites de balance por nivel de equipo en `config.yml` (`levels.l1.maxBal`, etc.) para evitar inflaciÃ³n econÃ³mica.
- Usa el permiso `AGX Clans.cost.bypass` con moderaciÃ³n (solo para operadores).

### 3. Permisos y comandos de administraciÃ³n

AGX Clans define decenas de nodos de permiso. Los comandos de administraciÃ³n (`/teama ...`) requieren `AGX Clans.admin` (por defecto solo `op`).

**Recomendaciones:**

- **No otorguÃ©s `AGX Clans.admin` a jugadores de confianza limitada.** Equivale a privilegios de operador sobre los equipos.
- Revisa `plugin.yml` para conocer todos los nodos de permiso antes de asignarlos.
- Usa nodos granulares si tu gestor de permisos lo permite (LuckPerms, etc.):
  - `AGX Clans.admin.score.*` â€” modificar puntuaciones
  - `AGX Clans.admin.money.*` â€” modificar balances
  - `AGX Clans.admin.purge` â€” reiniciar puntuaciones de todos los equipos (irreversible)
  - `AGX Clans.admin.disband` â€” dissolver equipos
  - `AGX Clans.admin.chest.*` â€” gestionar reclamaciones de cofres
  - `AGX Clans.admin.meta.*` â€” gestionar metadatos de equipos
- El nodo `AGX Clans.admin.selector` permite el uso de `@a` y `@p` en ciertos comandos; Ã³telo a no ser que sea estrictamente necesario.

### 4. Ender Chest compartido (`/team echest`)

Cada equipo tiene un ender chest compartido. Al disolverse un equipo o expulsar a un jugador, el plugin cierra los inventarios abiertos de ese ender chest para evitar duplicaciÃ³n de objetos.

**Recomendaciones:**

- MantÃ©n AGX Clans actualizado: versiones antiguas (antes de 5.1.4 y 5.1.6) tenÃ­an errores de duplicaciÃ³n (duplication glitches) en el ender chest.
- No otorgues `AGX Clans.echest` a jugadores no confiables si sospechas de exploits de inventario en tu versiÃ³n de servidor.

### 5. Claims de cofres (`/team chest claim`)

Los equipos pueden reclamar cofres fÃ­sicos del mundo. Solo los miembros del equipo (y aliados, si `allowAllyChests: true`) pueden abrirlos.

**Recomendaciones:**

- Revisa `allowAllyChests` en `config.yml` si no quieres que aliados accedan a cofres reclamados.
- Usa `AGX Clans.chest.bypass` (solo `op`) para permitir a administradores abrir cualquier cofre reclamado.
- Ten cuidado con la integraciÃ³n con **UltimateClaims**: si estÃ¡ activada, solo los owners pueden hacer claims.

### 6. Webhooks de Discord (extensiÃ³n)

Si usas `discord-extension`, AGX Clans envÃ­a eventos de equipo a Discord (creaciÃ³n, disoluciÃ³n, abandono, renombre, chat de equipo, chat de aliados).

**Recomendaciones:**

- Usa una URL de webhook dedicada y no la compartas pÃºblicamente.
- Revisa quÃ© eventos se envÃ­an para evitar filtraciÃ³n de informaciÃ³n sensible del servidor.
- El contenido de los mensajes de chat de equipo puede incluirse en los webhooks.

### 7. PlaceholderAPI y filtraciÃ³n de datos

Los placeholders de AGX Clans (ej. `%AGX Clans_team%`, `%AGX Clans_money%`, `%AGX Clans_rank%`) pueden usarse en otros plugins.

**Recomendaciones:**

- No expongas placeholders de balance o puntuaciÃ³n en canales pÃºblicos si no quieres que esa informaciÃ³n sea visible.
- Revisa quÃ© plugins de tu servidor usan placeholders de AGX Clans.

### 8. Actualizaciones automÃ¡ticas

Por defecto `checkUpdates: true` en `config.yml`. El plugin consulta SpigotMC para verificar si hay una versiÃ³n nueva.

**Recomendaciones:**

- MantÃ©n `checkUpdates: true` para recibir notificaciones de parches de seguridad.
- Si lo desactivas, revisa manualmente el changelog y SpigotMC periÃ³dicamente.

---

## Consideraciones de seguridad para desarrolladores

Si desarrollas extensiones o plugins que se integran con AGX Clans:

### 1. API pÃºblica

La API pÃºblica se encuentra en paquetes como:
- `com.booksaw.AGX Clans.Team`
- `com.booksaw.AGX Clans.TeamPlayer`
- `com.booksaw.AGX Clans.team.TeamManager`
- `com.booksaw.AGX Clans.extension.AGX ClansExtension`

**Recomendaciones:**

- No accedas a campos privados ni a clases internas (`com.booksaw.AGX Clans.team.storage.team.*`, `com.booksaw.AGX Clans.util.*`) directamente; usa la API pÃºblica.
- Algunos mÃ©todos de `Team` estÃ¡n marcados `@Deprecated(forRemoval = true)`; no los uses en cÃ³digo nuevo.
- Verifica siempre que `Team.getTeam(uuid)` o `Team.getTeam(name)` no retorne `null` antes de operar sobre el equipo.

### 2. Eventos

AGX Clans lanza eventos personalizados (paquete `customEvents` y `customEvents.post`). Los plugins de terceros pueden cancelar eventos como `TeamNameChangeEvent`, `DisbandTeamEvent`, `PromotePlayerEvent`, etc.

**Recomendaciones:**

- Si escuchas eventos de AGX Clans, maneja el caso `event.isCancelled()`.
- No asumas que un cambio de nombre, disoluciÃ³n o promociÃ³n se completÃ³ sin verificar el evento post correspondiente.

### 3. Almacenamiento y concurrencia

El acceso a datos de equipos no es necesariamente thread-safe en todas las operaciones. Algunas operaciones se ejecutan de forma asÃ­ncrona (histÃ³ricamente hubo problemas de race conditions en echest y SQL, corregidos en 5.1.7).

**Recomendaciones:**

- Opera sobre objetos `Team` y `TeamPlayer` principalmente desde el hilo principal del servidor (Bukkit main thread).
- Si usas almacenamiento SQL, ten en cuenta que las consultas pueden ser asÃ­ncronas; no asumas consistencia inmediata sin sincronizaciÃ³n adecuada.

### 4. Extensiones

Las extensiones se cargan desde `plugins/AGX Clans/extensions/`. Implementan `AGX ClansExtension` y se inicializan vÃ­a `ExtensionManager`.

**Recomendaciones:**

- Firmar los JARs de extensiones si es posible.
- No concedas permisos excesivos a extensiones de terceros no auditadas.
- Revisa el cÃ³digo de cualquier extensiÃ³n antes de instalarla en un servidor de producciÃ³n.

### 5. Dependencias y cadena de suministro

El proyecto usa Dependabot para actualizaciones semanales de dependencias Maven y GitHub Actions.

**Dependencias sensibles:**

- `org.spigotmc:spigot-api` â€” API de Minecraft
- `me.clip:placeholderapi` â€” placeholders
- `com.github.MilkBowl:VaultAPI` â€” economÃ­a y permisos
- `com.sk89q.worldguard:worldguard-bukkit` â€” regiones (excluye `paperlib` en el POM)
- `com.songoda:UltimateClaims` â€” claims (no disponible en Maven pÃºblico, se agrega manualmente)

**Recomendaciones:**

- Revisa las actualizaciones de Dependabot antes de aceptarlas en entornos de producciÃ³n.
- No agregues dependencias no verificadas al `pom.xml`.

---

## Historial de problemas de seguridad conocidos

SegÃºn `CHANGELOG.md`, se han corregido los siguientes problemas de seguridad o alto impacto:

| VersiÃ³n | Problema | Severidad |
|---|---|---|
| 5.1.9 | CorrecciÃ³n de descriciÃ³n de equipo que podÃ­a causar crash del servidor | Medio |
| 5.1.8 | Cierre forzado de ender chest al disolverse equipo | Medio |
| 5.1.7 | ProtecciÃ³n contra interacciÃ³n con ender chest sin equipo; race conditions en comandos | Alto |
| 5.1.6 | **UPDATE INMEDIATO** â€” ender chest no se cerraba al expulsar jugador (potencial de explotaciÃ³n) | CrÃ­tico |
| 5.1.5 | PÃ©rdida de objetos en ender chest con SQL | Alto |
| 5.1.4 | **Glitch de duplicaciÃ³n en ender chest** â€” actualizar inmediatamente | CrÃ­tico |
| 5.1.2 | Vulnerabilidad en tipo de datos SQL que permitÃ­a aumentar balance del equipo incorrectamente | Alto |
| 5.1.0 | Exploit de inyecciÃ³n en MiniMessage (minimessages injection exploit) | Alto |
| 5.0.0 | MigraciÃ³n a sistema de extensiones; cambios rotos en la API | â€” |

Si ejecutas una versiÃ³n anterior a 5.1.9, se recomienda actualizar lo antes posible.

---

## Contacto de seguridad

- **Correo:** booksaw224@gmail.com
- **Discord de soporte:** https://discord.gg/JF9DNs3 (usar solo para soporte general, no para reportar vulnerabilidades no pÃºblicas)
- **Issues pÃºblicos (solo NO vulnerabilidades):** https://github.com/booksaw/AGX Clans/issues

---

## Licencia y renuncia de responsabilidad

AGX Clans se distribuye bajo la **Licencia MIT**. El software se proporciona "tal cual", sin garantÃ­as de ningÃºn tipo. Los mantenedores no se hacen responsables de daÃ±os derivados del uso del plugin, incluyendo pero no limitado a pÃ©rdida de objetos, dinero de equipos, puntuaciones o tiempo de inactividad del servidor.

