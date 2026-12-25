package org.aegox.plugins.extensions.api;

import java.io.File;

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
        this.description = "";
        this.jarFile = jarFile;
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

    public String getName() { return name; }
    public String getVersion() { return version; }
    public String getAuthor() { return author; }
    public String getDescription() { return description; }
    public File getJarFile() { return jarFile; }
    public boolean isLoaded() { return loaded; }

    @Override
    public String toString() {
        return name + " v" + version + " by " + author + (loaded ? " [loaded]" : " [unloaded]");
    }
}
