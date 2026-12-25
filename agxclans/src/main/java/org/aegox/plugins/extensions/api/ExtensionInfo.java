package org.aegox.plugins.extensions.api;

import java.io.File;
import java.util.Objects;

/**
 * Información de una extensión cargada.
 * Contiene metadatos sobre la extensión cargada dinámicamente.
 *
 * @author aegox
 * @version 5.2.0
 */
public class ExtensionInfo {

    private final String name;
    private final String version;
    private final String author;
    private final String description;
    private final File jarFile;
    private final boolean loaded;

    public ExtensionInfo(String name, String version, String author, File jarFile) {
        this.name = name;
        this.version = version;
        this.author = author;
        this.jarFile = jarFile;
        this.description = "";
        this.loaded = true;
    }

    public ExtensionInfo(String name, String version, String author, String description, File jarFile) {
        this.name = name;
        this.version = version;
        this.author = author;
        this.description = description;
        this.jarFile = jarFile;
        this.loaded = true;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getAuthor() {
        return author;
    }

    public String getDescription() {
        return description;
    }

    public File getJarFile() {
        return jarFile;
    }

    public boolean isLoaded() {
        return loaded;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExtensionInfo that = (ExtensionInfo) o;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name + " v" + version + " by " + author + (loaded ? " [loaded]" : " [unloaded]");
    }
}
