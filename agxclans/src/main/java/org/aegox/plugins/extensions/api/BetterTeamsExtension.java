package org.aegox.plugins.extensions.api;

import org.aegox.plugins.core.Main;
import org.bukkit.plugin.Plugin;

import java.util.List;

/**
 * Interfaz para extensiones de BetterTeams / AGX Clans.
 * 
 * Las extensiones permiten agregar funcionalidad al plugin sin modificar
 * el núcleo principal. Cada extensión se carga desde un JAR en la carpeta
 * plugins/BetterTeams/extensions/.
 *
 * @author aegox
 * @version 5.2.0
 */
public interface BetterTeamsExtension {

    /**
     * Obtiene el nombre de la extensión.
     * @return Nombre único de la extensión
     */
    String getName();

    /**
     * Obtiene la versión de la extensión.
     * @return Versión de la extensión
     */
    String getVersion();

    /**
     * Obtiene el autor de la extensión.
     * @return Nombre del autor
     */
    String getAuthor();

    /**
     * Obtiene una descripción de la extensión.
     * @return Descripción de la extensión
     */
    default String getDescription() {
        return "No description provided";
    }

    /**
     * Obtiene la versión mínima de BetterTeams requerida.
     * @return Versión mínima requerida
     */
    default String getRequiredVersion() {
        return "5.2.0";
    }

    /**
     * Verifica si la extensión está habilitada.
     * @return true si está habilitada
     */
    default boolean isEnabled() {
        return true;
    }

    /**
     * Obtiene los permisos que esta extensión requiere.
     * @return Conjunto de nodos de permiso
     */
    default java.util.Set<String> getPermissions() {
        return java.util.Collections.emptySet();
    }

    /**
     * Se llama cuando la extensión se inicializa.
     * Aquí se registran comandos, listeners, eventos, etc.
     *
     * @param plugin Instancia principal de BetterTeams
     */
    void onEnable(Main plugin);

    /**
     * Se llama cuando la extensión se deshabilita.
     * Aquí se deben limpiar recursos, desregistrar eventos, etc.
     *
     * @param plugin Instancia principal de BetterTeams
     */
    void onDisable(Main plugin);
}
