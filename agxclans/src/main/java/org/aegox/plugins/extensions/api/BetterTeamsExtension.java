package org.aegox.plugins.extensions.api;

import org.aegox.plugins.core.Main;
import org.bukkit.plugin.Plugin;

import java.util.List;

/**
 * Interfaz para extensiones de AGX Clans / AGX Clans.
 * 
 * Las extensiones permiten agregar funcionalidad al plugin sin modificar
 * el nÃºcleo principal. Cada extensiÃ³n se carga desde un JAR en la carpeta
 * plugins/AGX Clans/extensions/.
 *
 * @author aegox
 * @version 5.2.0
 */
public interface AGX ClansExtension {

    /**
     * Obtiene el nombre de la extensiÃ³n.
     * @return Nombre Ãºnico de la extensiÃ³n
     */
    String getName();

    /**
     * Obtiene la versiÃ³n de la extensiÃ³n.
     * @return VersiÃ³n de la extensiÃ³n
     */
    String getVersion();

    /**
     * Obtiene el autor de la extensiÃ³n.
     * @return Nombre del autor
     */
    String getAuthor();

    /**
     * Obtiene una descripciÃ³n de la extensiÃ³n.
     * @return DescripciÃ³n de la extensiÃ³n
     */
    default String getDescription() {
        return "No description provided";
    }

    /**
     * Obtiene la versiÃ³n mÃ­nima de AGX Clans requerida.
     * @return VersiÃ³n mÃ­nima requerida
     */
    default String getRequiredVersion() {
        return "5.2.0";
    }

    /**
     * Verifica si la extensiÃ³n estÃ¡ habilitada.
     * @return true si estÃ¡ habilitada
     */
    default boolean isEnabled() {
        return true;
    }

    /**
     * Obtiene los permisos que esta extensiÃ³n requiere.
     * @return Conjunto de nodos de permiso
     */
    default java.util.Set<String> getPermissions() {
        return java.util.Collections.emptySet();
    }

    /**
     * Se llama cuando la extensiÃ³n se inicializa.
     * AquÃ­ se registran comandos, listeners, eventos, etc.
     *
     * @param plugin Instancia principal de AGX Clans
     */
    void onEnable(Main plugin);

    /**
     * Se llama cuando la extensiÃ³n se deshabilita.
     * AquÃ­ se deben limpiar recursos, desregistrar eventos, etc.
     *
     * @param plugin Instancia principal de AGX Clans
     */
    void onDisable(Main plugin);
}

