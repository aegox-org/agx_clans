package org.aegox.plugins.extensions.api;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Interfaz base para todas las extensiones de BetterTeams / AGX Clans.
 * Cada extensión implementa esta clase para añadir funcionalidad al plugin
 * sin modificar el núcleo.
 *
 * <p>Las extensiones se cargan desde la carpeta {@code plugins/BetterTeams/extensions/}
 * y se inicializan durante el {@code onEnable} del plugin principal.</p>
 */
public interface BetterTeamsExtension {

    /**
     * Nombre único de la extensión (ej. "DiscordExtension", "LuckPermsExtension").
     */
    String getName();

    /**
     * Versión de la extensión (ej. "1.0.0").
     */
    String getVersion();

    /**
     * Autor de la extensión.
     */
    String getAuthor();

    /**
     * Descripción corta de qué hace la extensión.
     */
    default String getDescription() {
        return "No description provided";
    }

    /**
     * Versión mínima de BetterTeams requerida.
     */
    default String getRequiredVersion() {
        return "5.2.0";
    }

    /**
     * Se llama cuando el plugin se inicia y esta extensión debe inicializarse.
     * Aquí se registran comandos, listeners, placeholders, webhooks, etc.
     *
     * @param plugin instancia principal de BetterTeams
     */
    void onEnable(Main plugin);

    /**
     * Se llama cuando el plugin se desactiva o la extensión se descarga.
     * Aquí se deben cancelar tareas, desregistrar listeners y cerrar conexiones.
     *
     * @param plugin instancia principal de BetterTeams
     */
    void onDisable(Main plugin);

    /**
     * Indica si la extensión está habilitada actualmente.
     */
    default boolean isEnabled() {
        return true;
    }

    /**
     * Permite a la extensión declarar permisos que se registrarán automáticamente
     * en el plugin cuando se habilita.
     *
     * @return conjunto de nodos de permiso (ej. "agxclans.discord.chatspy")
     */
    default java.util.Set<String> getPermissions() {
        return java.util.Collections.emptySet();
    }
}
