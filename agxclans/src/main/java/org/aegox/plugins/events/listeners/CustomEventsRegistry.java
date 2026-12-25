package org.aegox.plugins.events.listeners;

import org.aegox.plugins.core.Main;
import org.bukkit.event.Event;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

/**
 * Registro de eventos personalizados de AGX Clans.
 * Otros plugins pueden escuchar: ClanCreateEvent, ClanDisbandEvent, ClanPromoteEvent, ClanWarDeclaredEvent.
 */
public class CustomEventsRegistry {

    private final Main plugin;

    public CustomEventsRegistry(Main plugin) {
        this.plugin = plugin;
    }

    public void registerCustomEvent(Class<? extends Event> eventClass) {
        try {
            plugin.getServer().getPluginManager().registerEvent(
                eventClass,
                null,
                org.bukkit.event.EventPriority.NORMAL,
                (listener, event) -> {
                    // HandlerList.runListeners no estÃ¡ disponible directamente en esta API version
                    // Los eventos se manejan a travÃ©s del plugin manager estÃ¡ndar
                },
                plugin,
                false
            );
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Error registrando evento personalizado: " + eventClass.getName(), e);
        }
    }
}

