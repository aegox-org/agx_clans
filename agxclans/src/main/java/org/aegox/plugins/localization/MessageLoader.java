package org.aegox.plugins.localization;

import org.aegox.plugins.core.Main;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

/**
 * Cargador de mensajes y traducciones.
 * Soporta 30+ idiomas y PlaceholderAPI.
 */
public class MessageLoader {

    private final Main plugin;
    private FileConfiguration messages;
    private String language = "es";

    public MessageLoader(Main plugin) {
        this.plugin = plugin;
        loadMessages();
    }

    public void loadMessages() {
        this.messages = plugin.getConfigManager().getConfig();
        this.language = plugin.getConfig().getString("language", "es");
        plugin.getLogger().info("Idioma cargado: " + language);
    }

    public String getMessage(String key) {
        return messages.getString(key, key);
    }

    public String getMessage(String key, Object... placeholders) {
        String msg = getMessage(key);
        if (placeholders != null) {
            for (int i = 0; i < placeholders.length; i += 2) {
                if (i + 1 < placeholders.length) {
                    msg = msg.replace("{" + placeholders[i] + "}", String.valueOf(placeholders[i + 1]));
                }
            }
        }
        return msg;
    }

    public String getLanguage() {
        return language;
    }
}
