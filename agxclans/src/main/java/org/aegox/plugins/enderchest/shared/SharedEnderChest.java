package org.aegox.plugins.enderchest.shared;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ender Chest compartido por clan.
 * Soporta modo compartido (un inventario para todo el clan) o individual (vista filtrada por jugador).
 * Cierre automático al expulsar jugador o disolver clan para evitar duplicación de objetos.
 * Incluye validación de membresía para prevenir exploits de acceso no autorizado.
 */
public class SharedEnderChest {

    private final Main plugin;
    private final Map<UUID, Inventory> clanEchests = new ConcurrentHashMap<>();
    private final Set<UUID> adminViewers = new HashSet<>();
    private final boolean sharedMode; // true = compartido, false = individual por jugador

    public SharedEnderChest(Main plugin) {
        this.plugin = plugin;
        this.sharedMode = plugin.getConfig().getBoolean("echest.sharedMode", true);
    }

    /**
     * Obtiene el ender chest de un clan. Valida que el viewer sea miembro del clan
     * a menos que sea admin con permiso especial.
     */
    public Inventory getEchest(Team clan, Player viewer) {
        if (viewer == null || clan == null) {
            return null;
        }

        UUID viewerUUID = viewer.getUniqueId();
        UUID clanId = clan.getId();

        // Verificar si es admin viewer (permite acceso a cualquier ender chest)
        if (adminViewers.contains(viewerUUID)) {
            return clanEchests.computeIfAbsent(clanId, k -> {
                Inventory inv = Bukkit.createInventory(null, 54, "Ender Chest del Clan (Admin): " + clan.getName());
                return inv;
            });
        }

        // Verificar membresía del clan
        if (!clan.isMember(viewerUUID)) {
            plugin.getLogger().warning("Intento de acceso no autorizado a ender chest: " + viewerUUID + " -> clan " + clanId);
            return null;
        }

        if (sharedMode) {
            // Un inventario para todo el clan
            return clanEchests.computeIfAbsent(clanId, k -> {
                Inventory inv = Bukkit.createInventory(null, 54, "Ender Chest del Clan: " + clan.getName());
                return inv;
            });
        } else {
            // Vista individual por jugador (filtrada)
            String key = clanId + ":" + viewerUUID;
            // En modo individual, cada jugador ve su propio ender chest normal
            return viewer.getEnderChest();
        }
    }

    public void closeViewers(Team clan) {
        if (clan == null) return;

        Inventory echest = clanEchests.get(clan.getId());
        if (echest == null) return;

        for (HumanEntity viewer : new ArrayList<>(echest.getViewers())) {
            viewer.closeInventory();
            if (viewer instanceof Player) {
                adminViewers.remove(((Player) viewer).getUniqueId());
            }
        }
    }

    public boolean isAdminViewer(Player player) {
        if (player == null) return false;
        return adminViewers.contains(player.getUniqueId());
    }

    public void setAdminViewer(Player player, boolean value) {
        if (player == null) return;
        if (value) adminViewers.add(player.getUniqueId());
        else adminViewers.remove(player.getUniqueId());
    }

    public Inventory getAdminEchest(Team clan) {
        // Admin puede ver el ender chest de cualquier clan
        if (clan == null) return null;
        return clanEchests.computeIfAbsent(clan.getId(), k -> {
            Inventory inv = Bukkit.createInventory(null, 54, "Ender Chest del Clan (Admin): " + clan.getName());
            return inv;
        });
    }

    public int getMaxSlots() {
        return plugin.getConfig().getInt("echest.maxSlots", 54);
    }

    public void removeClanEchest(Team clan) {
        if (clan != null) {
            clanEchests.remove(clan.getId());
        }
    }

    /**
     * Valida si un jugador puede acceder al ender chest de un clan específico.
     */
    public boolean canAccessEchest(Player player, Team clan) {
        if (player == null || clan == null) return false;
        if (clan.isMember(player.getUniqueId())) return true;
        if (adminViewers.contains(player.getUniqueId())) return true;
        return false;
    }
}
