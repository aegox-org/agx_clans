# AGX Clans ðŸ†

**Sistema de Equipos/Clanes para Minecraft**  
Compatible con **1.19.x, 1.20.x, 1.21.x y 26.x.x**  
**Paquete:** `org.aegox.plugins` | **VersiÃ³n:** 5.2.0

> ðŸ“– **Wiki:** https://AGX Clans.booksaw.dev/  
> ðŸ’¬ **Discord:** https://discord.gg/JF9DNs3  
> ðŸ›’ **SpigotMC:** https://www.spigotmc.org/resources/better-teams.17129/

---

## Tabla de Contenidos

- [IntroducciÃ³n](#introducciÃ³n)
- [Requisitos del Sistema](#requisitos-del-sistema)
- [InstalaciÃ³n](#instalaciÃ³n)
- [Comandos](#comandos)
- [Permisos](#permisos)
- [Almacenamiento](#almacenamiento)
- [Roles de Clan](#roles-de-clan)
- [Sistema de Aliados y Guerra](#sistema-de-aliados-y-guerra)
- [EconomÃ­a y Banco](#economÃ­a-y-banco)
- [Warps](#warps)
- [Claims de Cofres](#claims-de-cofres)
- [Ender Chest Compartido](#ender-chest-compartido)
- [Niveles y PuntuaciÃ³n](#niveles-y-puntuaciÃ³n)
- [GUI de MenÃºs](#gui-de-menÃºs)
- [Integraciones](#integraciones)
- [Seguridad y AuditorÃ­a](#seguridad-y-auditorÃ­a)
- [PlaceholderAPI](#placeholderapi)
- [Extensiones](#extensiones)
- [Construir desde CÃ³digo](#construir-desde-cÃ³digo)
- [GitHub Actions / CI](#github-actions-ci)
- [Licencia](#licencia)

---

## IntroducciÃ³n

AGX Clans permite a los jugadores crear y gestionar clanes (equipos) en servidores de Minecraft. Incluye chat privado, hogar compartido, banco de clan, warps, reclamaciÃ³n de cofres, ender chest compartido, niveles escalonados, sistema de alianzas y guerras, puntuaciÃ³n/leaderboards, y mucho mÃ¡s.

El plugin estÃ¡ diseÃ±ado para servidores de supervivencia, facciones, minijuegos y redes que buscan fomentar el trabajo en equipo y la competencia saludable.

---

## Requisitos del Sistema

| Componente | VersiÃ³n MÃ­nima | VersiÃ³n Recomendada |
|------------|----------------|---------------------|
| Minecraft Java Edition | 1.19.x | 1.21.x / 26.x.x |
| Java | 21 | 21+ |
| Servidor | Spigot / Paper / Folia | Folia (soportado nativamente) |
| Build | Maven 3.8+ | Maven 3.9+ |

### Versiones de Minecraft Soportadas

| Serie | Java MÃ­nimo | Estado |
|-------|-------------|--------|
| 1.19.x | 16 | âœ… |
| 1.20.x | 17 | âœ… |
| 1.21.x | 21 | âœ… |
| 26.x.x | 25 | âœ… |

---

## InstalaciÃ³n

1. Descarga el JAR compilado desde GitHub Releases o compÃ­lalo tÃº mismo.
2. Coloca `AGX Clans.jar` en la carpeta `plugins/` de tu servidor.
3. Reinicia el servidor (o usa `/reload` si lo soporta tu versiÃ³n).
4. Se generarÃ¡ automÃ¡ticamente la carpeta `plugins/AGX Clans/` con:
   - `config.yml` â€” ConfiguraciÃ³n principal
   - `roles.yml` â€” Roles de clan personalizables
   - `messages.yml` â€” Mensajes en espaÃ±ol
   - `teams.db` â€” Base de datos SQLite (por defecto)
   - `logs/audit.log` â€” Logs de auditorÃ­a
5. Edita `config.yml` segÃºn tus necesidades.
6. Usa `/clan reload` para aplicar cambios sin reiniciar.

---

## Comandos

### Comandos de Jugador (`/clan`)

| Comando | DescripciÃ³n | Permiso |
|---------|-------------|---------|
| `/clan create <nombre> [tag]` | Crea un nuevo clan | `org.aegox.plugin.clans.create` |
| `/clan join <clan>` | Se une a un clan | `org.aegox.plugin.clans.join` |
| `/clan leave` | Abandona tu clan actual | `org.aegox.plugin.clans.leave` |
| `/clan disband` | Disuelve tu clan | `org.aegox.plugin.clans.disband` |
| `/clan info` | Ver informaciÃ³n de tu clan | `org.aegox.plugin.clans.info` |
| `/clan name <nombre>` | Cambia nombre del clan | `org.aegox.plugin.clans.name` |
| `/clan tag [etiqueta]` | Establece etiqueta del clan | `org.aegox.plugin.clans.tag` |
| `/clan description [texto]` | DescripciÃ³n del clan | `org.aegox.plugin.clans.description` |
| `/clan color <color>` | Cambia color del clan | `org.aegox.plugin.clans.color` |
| `/clan title [tÃ­tulo]` | TÃ­tulo dentro del clan | `org.aegox.plugin.clans.title` |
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
| `/clan top` | Leaderboard puntuaciÃ³n | `org.aegox.plugin.clans.top` |
| `/clan baltop` | Leaderboard balance | `org.aegox.plugin.clans.baltop` |
| `/clan rank [clan]` | Ver rango de clan | `org.aegox.plugin.clans.rank` |
| `/clan rankup` | Subir nivel de clan | `org.aegox.plugin.clans.rankup` |
| `/clan list [pÃ¡gina]` | Lista de clanes | `org.aegox.plugin.clans.list` |
| `/clan ally <clan>` | Solicitar alianza | `org.aegox.plugin.clans.ally` |
| `/clan neutral <clan>` | Romper alianza | `org.aegox.plugin.clans.neutral` |
| `/clan pvp` | PvP interno del clan | `org.aegox.plugin.clans.pvp` |
| `/clan gui` | Abrir menÃº GUI | `org.aegox.plugin.clans.standard` |
| `/clan help` | Ayuda de comandos | `org.aegox.plugin.clans.standard` |

### Comandos de Administrador (`/aegoxclan` o `/agxclan`)

| Comando | DescripciÃ³n | Permiso |
|---------|-------------|---------|
| `/aegoxclan reload` | Recargar configuraciÃ³n | `org.aegox.plugin.clans.admin.reload` |
| `/aegoxclan purge` | Reiniciar puntuaciones | `org.aegox.plugin.clans.admin.purge` |
| `/aegoxclan disband <clan>` | Disolver clan | `org.aegox.plugin.clans.admin.disband` |
| `/aegoxclan score add\|set\|remove <clan> <cant>` | Modificar puntuaciÃ³n | `org.aegox.plugin.clans.admin.score.*` |
| `/aegoxclan money add\|set\|remove <clan> <cant>` | Modificar balance | `org.aegox.plugin.clans.admin.money.*` |
| `/aegoxclan echest <clan>` | Ver ender chest de clan | `org.aegox.plugin.clans.echest.admin` |
| `/aegoxclan claim admin` | Admin de claims | `org.aegox.plugin.clans.claim.admin` |

---

## Permisos

Todos los permisos usan el prefijo `org.aegox.plugin.clans.*`:

- `org.aegox.plugin.clans.standard` â€” Acceso bÃ¡sico al sistema (default: true)
- `org.aegox.plugin.clans.admin` â€” Acceso a comandos de admin (default: op)
- `org.aegox.plugin.clans.cooldown.bypass` â€” Saltar enfriamientos (default: op)
- `org.aegox.plugin.clans.cost.bypass` â€” Saltar costos (default: op)
- `org.aegox.plugin.clans.warmup.bypass` â€” Saltar calentamiento (default: op)
- `org.aegox.plugin.clans.chest.bypass` â€” Saltar reclamaciones (default: op)
- `org.aegox.plugin.clans.limit.<numero>` â€” LÃ­mite de tamaÃ±o de clan (default: false)

---

## Almacenamiento

AGX Clans soporta mÃºltiples motores de almacenamiento:

### SQLite (por defecto)
- Archivo local: `plugins/AGX Clans/teams.db`
- No requiere servidor externo
- Ideal para servidores pequeÃ±os/medianos

### MySQL / MariaDB / PostgreSQL
- Para redes grandes y servidores con muchos clanes
- Configurar en `config.yml` bajo la secciÃ³n `database`

**ConfiguraciÃ³n en `config.yml`:**
```yaml
storageType: SQLITE  # O MYSQL, MARIADB, POSTGRESQL

database:
  host: localhost
  port: 3306
  database: AGX Clans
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
      - AGX Clans.chat
      - AGX Clans.warp

  ADMIN:
    display-name: "Administrador"
    hierarchy: 10
    color: "GOLD"
    permissions:
      - AGX Clans.invite
      - AGX Clans.kick
      - AGX Clans.promote

  OWNER:
    display-name: "DueÃ±o"
    hierarchy: 100
    color: "RED"
    permissions:
      - "*"
```

---

## Sistema de Aliados y Guerra

AGX Clans soporta tres estados de relaciÃ³n entre clanes:

| Estado | DescripciÃ³n |
|--------|-------------|
| **Aliado BÃ¡sico (lv1)** | Chat compartido, no ayuda en guerra |
| **Aliado Avanzado (lv2)** | Chat compartido + ayuda en guerra |
| **Neutral** | RelaciÃ³n por defecto |
| **Enemigo** | Guerra declarada, PvP habilitado entre clanes |

Los niveles de alianza se escalan segÃºn el nivel del clan. Hay un lÃ­mite de aliados configurable.

---

## EconomÃ­a y Banco

- **Vault** si estÃ¡ instalado, o **sistema interno** si no.
- **Impuestos (team tax):** Configurable porcentaje de ganancias que va al banco del clan.
- **LÃ­mites de balance:** Por nivel de clan (configurable en `config.yml`).

---

## Warps

- Warps pueden ser **pÃºblicos** (cualquier jugador) o **privados** (solo miembros del clan con contraseÃ±a opcional).
- LÃ­mite de warps por nivel de clan (escalonado).
- Soporte para colores hex, RGB y legacy.

---

## Claims de Cofres

- Reclama cofres fÃ­sicos para tu clan.
- **ConfiguraciÃ³n individual por clan:** El clan A puede permitir que aliados abran sus cofres, el clan B no.
- **ProtecciÃ³n:** Hoppers, pistones y rotura de cofres reclamados estÃ¡n protegidos.
- Comando: `/clan claim view`

---

## Ender Chest Compartido

- Modo **compartido**: Un inventario para todo el clan.
- Modo **individual**: Cada jugador ve su propio ender chest.
- **Cierre automÃ¡tico** al expulsar miembro o disolver el clan (evita duplicaciÃ³n de objetos).
- Administradores con permiso pueden ver el ender chest de cualquier clan.

---

## Niveles y PuntuaciÃ³n

Los niveles son escalonados por tramos:

| Nivel | Miembros | Warps | Claims | Balance MÃ¡x. |
|-------|----------|-------|--------|--------------|
| 1-10 | 5 | 2 | 2 | 10,000 |
| 11-25 | 10 | 4 | 4 | 100,000 |
| 26-50 | 20 | 8 | 8 | Configurable |
| 50+ | 50 | 16 | 16 | Configurable |

- `/clan top` â€” Leaderboard por puntuaciÃ³n
- `/clan baltop` â€” Leaderboard por balance

---

## GUI de MenÃºs

Usa `/clan gui` para abrir un menÃº interactivo con:
- InformaciÃ³n del clan
- GestiÃ³n de miembros
- Aliados y guerra
- Ender chest
- Warps
- Hogar del clan
- Salir del clan

---

## Integraciones

| Plugin | IntegraciÃ³n |
|--------|-------------|
| **PlaceholderAPI** | `%agx_clan_name%`, `%agx_clan_tag%`, `%agx_clan_rank%`, `%agx_clan_balance%`, `%agx_clan_members%`, `%agx_clan_level%`, `%agx_clan_score%`, `%agx_clan_color%` |
| **HolographicDisplays / DecentHolograms** | Hologramas de leaderboard (top puntuaciÃ³n y balance) |
| **Lunar Client Apollo** | Marcadores de compaÃ±eros arriba de la cabeza, minimapa, HUD de direcciÃ³n |
| **Discord Webhooks** | 2 niveles: Canal oficial del servidor + Canal por clan |

---

## PlaceholderAPI

Placeholders disponibles (requiere PlaceholderAPI instalado):

```
%agx_clan_name%       â†’ Nombre del clan
%agx_clan_tag%        â†’ Etiqueta del clan
%agx_clan_rank%       â†’ Rango en leaderboard
%agx_clan_balance%    â†’ Balance del banco del clan
%agx_clan_members%    â†’ NÃºmero de miembros
%agx_clan_level%      â†’ Nivel del clan
%agx_clan_score%      â†’ PuntuaciÃ³n del clan
%agx_clan_color%      â†’ Color del clan
```

---

## Seguridad y AuditorÃ­a

- **Rate limiting:** Evita spam de comandos por jugador.
- **Logs de auditorÃ­a:** `plugins/AGX Clans/logs/audit.log` registra quiÃ©n creÃ³, disolviÃ³, promoviÃ³, pateÃ³, banneÃ³, declarÃ³ guerra.
- **SanitizaciÃ³n de entrada:** Bloquea palabras peligrosas (nazi, sexo, porno, hack, exploit, etc.) y sus variantes (naz1, s3xo, p0rno, etc.).
- **Tiempos de espera:** Tiempo configurable para salir de un clan, unirse a uno nuevo o crear uno nuevo.
- **Cifrado:** Datos sensibles (contraseÃ±as de warps, metadatos) cifrados con AES-256.

---

## Extensiones

AGX Clans soporta extensiones independientes en `plugins/AGX Clans/extensions/`. Implementa la interfaz `AGX ClansExtension` para crear tu propia extensiÃ³n.

---

## Construir desde CÃ³digo

El proyecto usa **Maven** con paquete `org.aegox.plugins`:

```bash
# Clonar el repositorio
git clone https://github.com/TU_USUARIO/AGX Clans.git
cd AGX Clans

# Compilar y empaquetar
mvn clean package

# Ejecutar pruebas
mvn test

# El JAR se genera en: server/plugins/AGX Clans.jar
```

---

## GitHub Actions / CI

El repositorio incluye flujos de trabajo de GitHub Actions:

1. **Maven Build** (`.github/workflows/maven-build.yml`): Compila y ejecuta pruebas en cada push/PR a `master`. Sube el JAR como artifact y publica en Releases si hay un tag.
2. **Validate Javadocs** (`.github/workflows/validate-javadocs.yml`): Valida que los Javadocs se generen correctamente.

### Â¿QuÃ© necesitas hacer para usar GitHub Actions?

1. Sube este cÃ³digo a un repositorio de GitHub (pÃºblico o privado).
2. Ve a la pestaÃ±a **Actions** en tu repositorio y habilita GitHub Actions.
3. Los workflows se ejecutarÃ¡n automÃ¡ticamente en cada push a `master`.
4. Para publicar en Releases, crea un tag (ej. `git tag v5.2.0 && git push origin v5.2.0`).

---

## Licencia

AGX Clans se distribuye bajo la **Licencia MIT**. Consulta el archivo `LICENSE` para el texto completo.

---

*VersiÃ³n actual: **5.2.0** | Paquete: `org.aegox.plugins` | Soporte: 1.19.x, 1.20.x, 1.21.x, 26.x.x*

