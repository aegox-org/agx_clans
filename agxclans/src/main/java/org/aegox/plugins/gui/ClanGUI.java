package org.aegox.plugins.gui;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

/**
 * GUI de menú para gestión de clanes.
 * Abierto con /clan gui
 */
public class ClanGUI implements Listener {

    private final Main plugin;

    public ClanGUI(Main plugin) {
        this.plugin = plugin;
    }

    public void openMainMenu(Player player) {
        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.GOLD + "Menú de Clan");

        if (team == null) {
            // Jugador sin clan
            gui.setItem(10, createItem(Material.CHEST, ChatColor.GREEN + "Crear Clan", Arrays.asList(
                ChatColor.GRAY + "Crea tu propio clan",
                ChatColor.GRAY + "Costo: configurable"
            )));
            gui.setItem(12, createItem(Material.PLAYER_HEAD, ChatColor.YELLOW + "Unirse a Clan", Arrays.asList(
                ChatColor.GRAY + "Busca un clan al que unirte",
                ChatColor.GRAY + "/clan join <nombre>"
            )));
            gui.setItem(14, createItem(Material.BOOK, ChatColor.WHITE + "Lista de Clanes", Arrays.asList(
                ChatColor.GRAY + "Ver todos los clanes del servidor",
                ChatColor.GRAY + "/clan list"
            )));
        } else {
            // Jugador con clan
            gui.setItem(10, createItem(Material.WHITE_BANNER, ChatColor.GREEN + "Información del Clan", Arrays.asList(
                ChatColor.WHITE + "Nombre: " + ChatColor.YELLOW + team.getName(),
                ChatColor.WHITE + "Tag: " + ChatColor.YELLOW + team.getTag(),
                ChatColor.WHITE + "Nivel: " + ChatColor.YELLOW + team.getLevel(),
                ChatColor.WHITE + "Miembros: " + ChatColor.YELLOW + team.getMembers().size()
            )));
            gui.setItem(11, createItem(Material.PLAYER_HEAD, ChatColor.YELLOW + "Miembros", Arrays.asList(
                ChatColor.GRAY + "Ver y gestionar miembros",
                ChatColor.GRAY + "" + team.getMembers().size() + "/" + team.getMemberLimit()
            )));
            gui.setItem(12, createItem(Material.WHITE_BANNER, ChatColor.BLUE + "Aliados y Guerra", Arrays.asList(
                ChatColor.GRAY + "Gestionar relaciones",
                ChatColor.GRAY + "Aliados: " + team.getAllies().size(),
                ChatColor.RED + "Enemigos: " + team.getEnemies().size()
            )));
            gui.setItem(13, createItem(Material.CHEST, ChatColor.YELLOW + "Ender Chest del Clan", Arrays.asList(
                ChatColor.GRAY + "Abrir ender chest compartido",
                ChatColor.GRAY + "/clan echest"
            )));
            gui.setItem(14, createItem(Material.COMPASS, ChatColor.AQUA + "Warps del Clan", Arrays.asList(
                ChatColor.GRAY + "Ver y teleportar a warps",
                ChatColor.GRAY + "/clan warp <nombre>"
            )));
            gui.setItem(15, createItem(Material.WHITE_BED, ChatColor.GREEN + "Hogar del Clan", Arrays.asList(
                ChatColor.GRAY + "Teleportar al hogar",
                ChatColor.GRAY + "/clan home"
            )));
            gui.setItem(16, createItem(Material.BARRIER, ChatColor.RED + "Salir del Clan", Arrays.asList(
                ChatColor.GRAY + "Abandonar tu clan actual",
                ChatColor.RED + "¡Perderás tu rol y progreso!"
            )));
        }

        player.openInventory(gui);
    }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        Inventory inventory = event.getInventory();
        String viewTitle = event.getView().getTitle();

        if (viewTitle != null && viewTitle.contains("Menú de Clan")) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.AIR) return;

            String name = clicked.getItemMeta() != null ? clicked.getItemMeta().getDisplayName() : "";

            if (name.contains("Crear Clan")) {
                player.closeInventory();
                player.sendMessage(ChatColor.YELLOW + "Usa: /clan create <nombre> [tag]");
            } else if (name.contains("Información")) {
                player.closeInventory();
                player.sendMessage(ChatColor.GOLD + "----- Información de Clan -----");
                Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
                if (team != null) {
                    player.sendMessage(ChatColor.WHITE + "Nombre: " + ChatColor.YELLOW + team.getName());
                    player.sendMessage(ChatColor.WHITE + "Tag: " + ChatColor.YELLOW + team.getTag());
                    player.sendMessage(ChatColor.WHITE + "Nivel: " + ChatColor.YELLOW + team.getLevel());
                    player.sendMessage(ChatColor.WHITE + "Balance: " + ChatColor.YELLOW + team.getBalance());
                }
            } else if (name.contains("Salir del Clan")) {
                player.closeInventory();
                player.sendMessage(ChatColor.RED + "Usa: /clan leave");
            } else {
                player.closeInventory();
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        String viewTitle = event.getView().getTitle();
        if (viewTitle != null && viewTitle.contains("Menú de Clan")) {
            // Limpieza si es necesario
        }
    }
}
