package org.aegox.plugins.enderchest.shared;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;

/**
 * Protección del ender chest compartido.
 * Cierra viewers automáticamente al expulsar/disolver clan.
 */
public class EnderChestProtectionListener implements Listener {

    private final Main plugin;
    private final SharedEnderChest sharedEnderChest;

    public EnderChestProtectionListener(Main plugin, SharedEnderChest sharedEnderChest) {
        this.plugin = plugin;
        this.sharedEnderChest = sharedEnderChest;
    }

    @EventHandler
    public void onOpen(InventoryOpenEvent event) {
        Player player = (Player) event.getPlayer();
        String title = event.getView().getTitle();

        if (title.contains("Ender Chest del Clan")) {
            if (sharedEnderChest.isAdminViewer(player)) {
                return; // Admin autorizado
            }

            // Verificar que el jugador pertenece al clan del ender chest
            // (aquí se validaría contra el TeamManager)
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        HumanEntity viewer = event.getPlayer();
        if (viewer instanceof Player) {
            sharedEnderChest.setAdminViewer((Player) viewer, false);
        }
    }

    /**
     * Cierra todos los ender chests de un clan al disolverlo o expulsar miembros.
     * Critico para evitar duplicación de objetos.
     */
    public void forceCloseClanEchest(Team clan) {
        sharedEnderChest.closeViewers(clan);
        sharedEnderChest.removeClanEchest(clan);
    }
}
