# BetterTeams 🏆

**Sistema de Equipos/Clanes para Minecraft**  
Compatible con **1.19.x, 1.20.x, 1.21.x y 26.x.x**  
**Paquete:** `org.aegox.plugins` | **Versión:** 5.2.0

> 📖 **Wiki:** https://betterteams.booksaw.dev/  
> 💬 **Discord:** https://discord.gg/JF9DNs3  
> 🛒 **SpigotMC:** https://www.spigotmc.org/resources/better-teams.17129/

---

## Tabla de Contenidos

- [Introducción](#introducción)
- [Requisitos del Sistema](#requisitos-del-sistema)
- [Instalación](#instalación)
- [Comandos](#comandos)
- [Permisos](#permisos)
- [Almacenamiento](#almacenamiento)
- [Roles de Clan](#roles-de-clan)
- [Sistema de Aliados y Guerra](#sistema-de-aliados-y-guerra)
- [Economía y Banco](#economía-y-banco)
- [Warps](#warps)
- [Claims de Cofres](#claims-de-cofres)
- [Ender Chest Compartido](#ender-chest-compartido)
- [Niveles y Puntuación](#niveles-y-puntuación)
- [GUI de Menús](#gui-de-menús)
- [Integraciones](#integraciones)
- [Seguridad y Auditoría](#seguridad-y-auditoría)
- [PlaceholderAPI](#placeholderapi)
- [Extensiones](#extensiones)
- [Construir desde Código](#construir-desde-código)
- [GitHub Actions / CI](#github-actions-ci)
- [Licencia](#licencia)

---

## Introducción

BetterTeams permite a los jugadores crear y gestionar clanes (equipos) en servidores de Minecraft. Incluye chat privado, hogar compartido, banco de clan, warps, reclamación de cofres, ender chest compartido, niveles escalonados, sistema de alianzas y guerras, puntuación/leaderboards, y mucho más.

El plugin está diseñado para servidores de supervivencia, facciones, minijuegos y redes que buscan fomentar el trabajo en equipo y la competencia saludable.

---

## Requisitos del Sistema

| Componente | Versión Mínima | Versión Recomendada |
|------------|----------------|---------------------|
| Minecraft Java Edition | 1.19.x | 1.21.x / 26.x.x |
| Java | 21 | 21+ |
| Servidor | Spigot / Paper / Folia | Folia (soportado nativamente) |
| Build | Maven 3.8+ | Maven 3.9+ |

### Versiones de Minecraft Soportadas

| Serie | Java Mínimo | Estado |
|-------|-------------|--------|
| 1.19.x | 16 | ✅ |
| 1.20.x | 17 | ✅ |
| 1.21.x | 21 | ✅ |
| 26.x.x | 25 | ✅ |

---

## Instalación

1. Descarga el JAR compilado desde GitHub Releases o compílalo tú mismo.
2. Coloca `BetterTeams.jar` en la carpeta `plugins/` de tu servidor.
3. Reinicia el servidor (o usa `/reload` si lo soporta tu versión).
4. Se generará automáticamente la carpeta `plugins/BetterTeams/` con:
   - `config.yml` — Configuración principal
   - `roles.yml` — Roles de clan personalizables
   - `messages.yml` — Mensajes en español
   - `teams.db` — Base de datos SQLite (por defecto)
   - `logs/audit.log` — Logs de auditoría
5. Edita `config.yml` según tus necesidades.
6. Usa `/clan reload` para aplicar cambios sin reiniciar.

---

## Comandos

### Comandos de Jugador (`/clan`)

| Comando | Descripción | Permiso |
|---------|-------------|---------|
| `/clan create <nombre> [tag]` | Crea un nuevo clan | `org.aegox.plugin.clans.create` |
| `/clan join <clan>` | Se une a un clan | `org.aegox.plugin.clans.join` |
| `/clan leave` | Abandona tu clan actual | `org.aegox.plugin.clans.leave` |
| `/clan disband` | Disuelve tu clan | `org.aegox.plugin.clans.disband` |
| `/clan info` | Ver información de tu clan | `org.aegox.plugin.clans.info` |
| `/clan name <nombre>` | Cambia nombre del clan | `org.aegox.plugin.clans.name` |
| `/clan tag [etiqueta]` | Establece etiqueta del clan | `org.aegox.plugin.clans.tag` |
| `/clan description [texto]` | Descripción del clan | `org.aegox.plugin.clans.description` |
| `/clan color <color>` | Cambia color del clan | `org.aegox.plugin.clans.color` |
| `/clan title [título]` | Título dentro del clan | `org.aegox.plugin.clans.title` |
| `/clan chat [mensaje]` | Chat privado del clan | `org.aegox.plugin.clans.chat` |
| `/clan allychat [mensaje]` | Chat de aliados | `org.aegox.plugin.clans.allychat` |
| `/clan home` | Teletransporta al hogar | `org.aegox.plugin.clans.home` |
| `/clan sethome` | Establece hogar del clan | `org.aegox.plugin.clans.sethome` |
| `/clan delhome` | Elimina hogar del clan | `org.aegox.plugin.clans.delhome` |
| `/clan anchor` | Anclaje de respawn | `org.aegox.plugin.clans.anchor` |
| `/clan setanchor <true/false>` | Configura anclaje | `org.aegox.plugin.clans.setanchor` |
| `/clan setwarp <nombre> [pass]` | Crea un warp | `org.aegox.plugin.clans.setwarp` |
| `/clan warp <nombre>` | Teletransporta a un warp | `org.aegox.plugin.clans.warp` |
| `/clan delwarp <nombre>` | Elimina un warp | `org.aegox.plugin.clans.delwarp` |
| `/clan warps` | Lista warps del clan | `org.aegox.plugin.clans.warps` |
| `/clan echest` | Ender chest compartido | `org.aegox.plugin.clans.echest` |
| `/clan claim view` | Ver claims de cofres | `org.aegox.plugin.clans.chest.claim` |
| `/clan chest claim` | Reclama cofre | `org.aegox.plugin.clans.chest.claim` |
| `/clan chest remove` | Elimina claim | `org.aegox.plugin.clans.chest.remove` |
| `/clan bal` | Ver balance del clan | `org.aegox.plugin.clans.balance` |
| `/clan deposit <cantidad>` | Depositar al banco | `org.aegox.plugin.clans.balance` |
| `/clan withdraw <cantidad>` | Retirar del banco | `org.aegox.plugin.clans.balance` |
| `/clan top` | Leaderboard puntuación | `org.aegox.plugin.clans.top` |
| `/clan baltop` | Leaderboard balance | `org.aegox.plugin.clans.baltop` |
| `/clan rank [clan]` | Ver rango de clan | `org.aegox.plugin.clans.rank` |
| `/clan rankup` | Subir nivel de clan | `org.aegox.plugin.clans.rankup` |
| `/clan list [página]` | Lista de clanes | `org.aegox.plugin.clans.list` |
| `/clan ally <clan>` | Solicitar alianza | `org.aegox.plugin.clans.ally` |
| `/clan neutral <clan>` | Romper alianza | `org.aegox.plugin.clans.neutral` |
| `/clan pvp` | PvP interno del clan | `org.aegox.plugin.clans.pvp` |
| `/clan gui` | Abrir menú GUI | `org.aegox.plugin.clans.standard` |
| `/clan help` | Ayuda de comandos | `org.aegox.plugin.clans.standard` |

### Comandos de Administrador (`/aegoxclan` o `/agxclan`)

| Comando | Descripción | Permiso |
|---------|-------------|---------|
| `/aegoxclan reload` | Recargar configuración | `org.aegox.plugin.clans.admin.reload` |
| `/aegoxclan purge` | Reiniciar puntuaciones | `org.aegox.plugin.clans.admin.purge` |
| `/aegoxclan disband <clan>` | Disolver clan | `org.aegox.plugin.clans.admin.disband` |
| `/aegoxclan score add\|set\|remove <clan> <cant>` | Modificar puntuación | `org.aegox.plugin.clans.admin.score.*` |
| `/aegoxclan money add\|set\|remove <clan> <cant>` | Modificar balance | `org.aegox.plugin.clans.admin.money.*` |
| `/aegoxclan echest <clan>` | Ver ender chest de clan | `org.aegox.plugin.clans.echest.admin` |
| `/aegoxclan claim admin` | Admin de claims | `org.aegox.plugin.clans.claim.admin` |

---

## Permisos

Todos los permisos usan el prefijo `org.aegox.plugin.clans.*`:

- `org.aegox.plugin.clans.standard` — Acceso básico al sistema (default: true)
- `org.aegox.plugin.clans.admin` — Acceso a comandos de admin (default: op)
- `org.aegox.plugin.clans.cooldown.bypass` — Saltar enfriamientos (default: op)
- `org.aegox.plugin.clans.cost.bypass` — Saltar costos (default: op)
- `org.aegox.plugin.clans.warmup.bypass` — Saltar calentamiento (default: op)
- `org.aegox.plugin.clans.chest.bypass` — Saltar reclamaciones (default: op)
- `org.aegox.plugin.clans.limit.<numero>` — Límite de tamaño de clan (default: false)

---

## Almacenamiento

BetterTeams soporta múltiples motores de almacenamiento:

### SQLite (por defecto)
- Archivo local: `plugins/BetterTeams/teams.db`
- No requiere servidor externo
- Ideal para servidores pequeños/medianos

### MySQL / MariaDB / PostgreSQL
- Para redes grandes y servidores con muchos clanes
- Configurar en `config.yml` bajo la sección `database`

**Configuración en `config.yml`:**
```yaml
storageType: SQLITE  # O MYSQL, MARIADB, POSTGRESQL

database:
  host: localhost
  port: 3306
  database: betterteams
  user: root
  password: password

encryptSensitiveData: true
encryptionKey: "cambia_esta_clave_por_una_segura_32_chars"
```

---

## Roles de Clan (`roles.yml`)

Cada servidor puede definir sus propios roles en `roles.yml`. Los roles se **pierden al salir del clan** y al unirse a otro se arranca de 0.

Ejemplo de `roles.yml`:
```yaml
roles:
  DEFAULT:
    display-name: "Miembro"
    hierarchy: 0
    color: "DEFAULT"
    permissions:
      - betterteams.chat
      - betterteams.warp

  ADMIN:
    display-name: "Administrador"
    hierarchy: 10
    color: "GOLD"
    permissions:
      - betterteams.invite
      - betterteams.kick
      - betterteams.promote

  OWNER:
    display-name: "Dueño"
    hierarchy: 100
    color: "RED"
    permissions:
      - "*"
```

---

## Sistema de Aliados y Guerra

BetterTeams soporta tres estados de relación entre clanes:

| Estado | Descripción |
|--------|-------------|
| **Aliado Básico (lv1)** | Chat compartido, no ayuda en guerra |
| **Aliado Avanzado (lv2)** | Chat compartido + ayuda en guerra |
| **Neutral** | Relación por defecto |
| **Enemigo** | Guerra declarada, PvP habilitado entre clanes |

Los niveles de alianza se escalan según el nivel del clan. Hay un límite de aliados configurable.

---

## Economía y Banco

- **Vault** si está instalado, o **sistema interno** si no.
- **Impuestos (team tax):** Configurable porcentaje de ganancias que va al banco del clan.
- **Límites de balance:** Por nivel de clan (configurable en `config.yml`).

---

## Warps

- Warps pueden ser **públicos** (cualquier jugador) o **privados** (solo miembros del clan con contraseña opcional).
- Límite de warps por nivel de clan (escalonado).
- Soporte para colores hex, RGB y legacy.

---

## Claims de Cofres

- Reclama cofres físicos para tu clan.
- **Configuración individual por clan:** El clan A puede permitir que aliados abran sus cofres, el clan B no.
- **Protección:** Hoppers, pistones y rotura de cofres reclamados están protegidos.
- Comando: `/clan claim view`

---

## Ender Chest Compartido

- Modo **compartido**: Un inventario para todo el clan.
- Modo **individual**: Cada jugador ve su propio ender chest.
- **Cierre automático** al expulsar miembro o disolver el clan (evita duplicación de objetos).
- Administradores con permiso pueden ver el ender chest de cualquier clan.

---

## Niveles y Puntuación

Los niveles son escalonados por tramos:

| Nivel | Miembros | Warps | Claims | Balance Máx. |
|-------|----------|-------|--------|--------------|
| 1-10 | 5 | 2 | 2 | 10,000 |
| 11-25 | 10 | 4 | 4 | 100,000 |
| 26-50 | 20 | 8 | 8 | Configurable |
| 50+ | 50 | 16 | 16 | Configurable |

- `/clan top` — Leaderboard por puntuación
- `/clan baltop` — Leaderboard por balance

---

## GUI de Menús

Usa `/clan gui` para abrir un menú interactivo con:
- Información del clan
- Gestión de miembros
- Aliados y guerra
- Ender chest
- Warps
- Hogar del clan
- Salir del clan

---

## Integraciones

| Plugin | Integración |
|--------|-------------|
| **PlaceholderAPI** | `%agx_clan_name%`, `%agx_clan_tag%`, `%agx_clan_rank%`, `%agx_clan_balance%`, `%agx_clan_members%`, `%agx_clan_level%`, `%agx_clan_score%`, `%agx_clan_color%` |
| **HolographicDisplays / DecentHolograms** | Hologramas de leaderboard (top puntuación y balance) |
| **Lunar Client Apollo** | Marcadores de compañeros arriba de la cabeza, minimapa, HUD de dirección |
| **Discord Webhooks** | 2 niveles: Canal oficial del servidor + Canal por clan |

---

## PlaceholderAPI

Placeholders disponibles (requiere PlaceholderAPI instalado):

```
%agx_clan_name%       → Nombre del clan
%agx_clan_tag%        → Etiqueta del clan
%agx_clan_rank%       → Rango en leaderboard
%agx_clan_balance%    → Balance del banco del clan
%agx_clan_members%    → Número de miembros
%agx_clan_level%      → Nivel del clan
%agx_clan_score%      → Puntuación del clan
%agx_clan_color%      → Color del clan
```

---

## Seguridad y Auditoría

- **Rate limiting:** Evita spam de comandos por jugador.
- **Logs de auditoría:** `plugins/BetterTeams/logs/audit.log` registra quién creó, disolvió, promovió, pateó, banneó, declaró guerra.
- **Sanitización de entrada:** Bloquea palabras peligrosas (nazi, sexo, porno, hack, exploit, etc.) y sus variantes (naz1, s3xo, p0rno, etc.).
- **Tiempos de espera:** Tiempo configurable para salir de un clan, unirse a uno nuevo o crear uno nuevo.
- **Cifrado:** Datos sensibles (contraseñas de warps, metadatos) cifrados con AES-256.

---

## Extensiones

BetterTeams soporta extensiones independientes en `plugins/BetterTeams/extensions/`. Implementa la interfaz `BetterTeamsExtension` para crear tu propia extensión.

---

## Construir desde Código

El proyecto usa **Maven** con paquete `org.aegox.plugins`:

```bash
# Clonar el repositorio
git clone https://github.com/TU_USUARIO/BetterTeams.git
cd BetterTeams

# Compilar y empaquetar
mvn clean package

# Ejecutar pruebas
mvn test

# El JAR se genera en: server/plugins/BetterTeams.jar
```

---

## GitHub Actions / CI

El repositorio incluye flujos de trabajo de GitHub Actions:

1. **Maven Build** (`.github/workflows/maven-build.yml`): Compila y ejecuta pruebas en cada push/PR a `master`. Sube el JAR como artifact y publica en Releases si hay un tag.
2. **Validate Javadocs** (`.github/workflows/validate-javadocs.yml`): Valida que los Javadocs se generen correctamente.

### ¿Qué necesitas hacer para usar GitHub Actions?

1. Sube este código a un repositorio de GitHub (público o privado).
2. Ve a la pestaña **Actions** en tu repositorio y habilita GitHub Actions.
3. Los workflows se ejecutarán automáticamente en cada push a `master`.
4. Para publicar en Releases, crea un tag (ej. `git tag v5.2.0 && git push origin v5.2.0`).

---

## Licencia

BetterTeams se distribuye bajo la **Licencia MIT**. Consulta el archivo `LICENSE` para el texto completo.

---

*Versión actual: **5.2.0** | Paquete: `org.aegox.plugins` | Soporte: 1.19.x, 1.20.x, 1.21.x, 26.x.x*
