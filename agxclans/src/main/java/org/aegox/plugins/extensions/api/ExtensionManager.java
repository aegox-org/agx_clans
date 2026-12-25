package org.aegox.plugins.extensions.api;

import org.aegox.plugins.core.Main;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Gestor de extensiones de BetterTeams / AGX Clans.
 *
 * <p>Descubre automáticamente archivos JAR en {@code plugins/BetterTeams/extensions/},
 * los carga con su propio {@link URLClassLoader} para evitar conflictos de clases,
 * e inicializa cada extensión que implemente {@link BetterTeamsExtension}.</p>
 */
public class ExtensionManager {

    private final Main plugin;
    private final File extensionsFolder;
    private final Map<String, BetterTeamsExtension> extensions = new ConcurrentHashMap<>();
    private final Map<String, ExtensionInfo> extensionInfos = new ConcurrentHashMap<>();
    private URLClassLoader extensionClassLoader;

    public ExtensionManager(Main plugin) {
        this.plugin = plugin;
        this.extensionsFolder = new File(plugin.getDataFolder(), "extensions");
        if (!extensionsFolder.exists()) {
            extensionsFolder.mkdirs();
        }
    }

    /**
     * Escanea la carpeta de extensiones y carga todas las extensiones válidas.
     * Se invoca durante {@code onEnable} del plugin principal.
     */
    public void initializeExtensions() {
        if (!extensionsFolder.exists()) {
            plugin.getLogger().info("Carpeta de extensiones no encontrada, creando: " + extensionsFolder.getAbsolutePath());
            extensionsFolder.mkdirs();
            return;
        }

        File[] jars = extensionsFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".jar"));
        if (jars == null || jars.length == 0) {
            plugin.getLogger().info("No se encontraron extensiones en " + extensionsFolder.getAbsolutePath());
            return;
        }

        List<URL> urls = new ArrayList<>();
        for (File jar : jars) {
            try {
                urls.add(jar.toURI().toURL());
            } catch (Exception e) {
                plugin.getLogger().severe("No se pudo agregar el JAR " + jar.getName() + " al classloader: " + e.getMessage());
            }
        }

        if (urls.isEmpty()) {
            return;
        }

        extensionClassLoader = new URLClassLoader(urls.toArray(new URL[0]), getClass().getClassLoader());

        for (File jar : jars) {
            try {
                loadExtension(jar);
            } catch (Exception e) {
                plugin.getLogger().severe("Error cargando extensión " + jar.getName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        plugin.getLogger().info("Extensiones cargadas: " + extensions.size() + " de " + jars.length + " archivos JAR");
    }

    /**
     * Carga una extensión desde un archivo JAR individual.
     * Busca clases que implementen {@link BetterTeamsExtension} y las instancia.
     */
    private void loadExtension(File jarFile) throws Exception {
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (entry.isDirectory() || !name.endsWith(".class") || name.contains("$")) {
                    continue;
                }

                String className = name.replace('/', '.').substring(0, name.length() - ".class".length());

                try {
                    Class<?> clazz = extensionClassLoader.loadClass(className);
                    if (BetterTeamsExtension.class.isAssignableFrom(clazz)
                            && !clazz.isInterface()
                            && !java.lang.reflect.Modifier.isAbstract(clazz.getModifiers())) {

                        BetterTeamsExtension extension = (BetterTeamsExtension) clazz.getDeclaredConstructor().newInstance();
                        String extName = extension.getName();

                        if (extensions.containsKey(extName)) {
                            plugin.getLogger().warning("Extensión duplicada '" + extName + "' ignorada (ya cargada desde " + extensionInfos.get(extName).getJarFile().getName() + ")");
                            continue;
                        }

                        extensions.put(extName, extension);
                        extensionInfos.put(extName, new ExtensionInfo(
                                extName,
                                extension.getVersion(),
                                extension.getAuthor(),
                                extension.getDescription(),
                                jarFile
                        ));

                        extension.onEnable(plugin);
                        plugin.getLogger().info("[Extensión] Cargada: " + extName + " v" + extension.getVersion() + " por " + extension.getAuthor());
                    }
                } catch (NoClassDefFoundError | NoSuchMethodError e) {
                    // Dependencias faltantes de la extensión, ignorar silenciosamente o advertir
                    plugin.getLogger().fine("Clase no cargable en " + className + ": " + e.getMessage());
                } catch (Exception e) {
                    plugin.getLogger().warning("Error instanciando clase " + className + ": " + e.getMessage());
                }
            }
        }
    }

    /**
     * Descarga todas las extensiones cargadas.
     */
    public void unloadExtensions() {
        List<BetterTeamsExtension> toUnload = new ArrayList<>(extensions.values());
        for (BetterTeamsExtension ext : toUnload) {
            try {
                ext.onDisable(plugin);
            } catch (Exception e) {
                plugin.getLogger().severe("Error desactivando extensión '" + ext.getName() + "': " + e.getMessage());
            }
        }
        extensions.clear();
        extensionInfos.clear();
        extensionClassLoader = null;
    }

    /**
     * Devuelve la extensión por su nombre, o null si no existe.
     */
    public BetterTeamsExtension getExtension(String name) {
        return extensions.get(name);
    }

    /**
     * Devuelve todas las extensiones cargadas.
     */
    public Collection<BetterTeamsExtension> getExtensions() {
        return Collections.unmodifiableCollection(extensions.values());
    }

    /**
     * Devuelve la metadata de todas las extensiones.
     */
    public Map<String, ExtensionInfo> getExtensionInfos() {
        return Collections.unmodifiableMap(extensionInfos);
    }

    /**
     * Indica si una extensión con el nombre dado está cargada y activa.
     */
    public boolean isExtensionLoaded(String name) {
        return extensions.containsKey(name);
    }

    /**
     * Devuelve el ClassLoader usado para cargar las extensiones (puede ser null si no se ha inicializado).
     */
    public URLClassLoader getExtensionClassLoader() {
        return extensionClassLoader;
    }

    /**
     * Verifica si una extensión específica está habilitada.
     */
    public boolean isExtensionEnabled(String name) {
        BetterTeamsExtension ext = extensions.get(name);
        return ext != null && ext.isEnabled();
    }
}
