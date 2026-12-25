package org.aegox.plugins.shop;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Sistema de tienda de equipos (team shop).
 * Permite a los equipos comprar mejoras, warps adicionales, niveles, etc.
 * usando el banco del equipo.
 */
public class TeamShop {

    private final Main plugin;

    public TeamShop(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Compra un nivel adicional para el equipo.
     */
    public boolean buyLevel(Team team, Player buyer) {
        if (team == null || buyer == null) return false;
        int currentLevel = team.getLevel();
        int cost = 5000 * currentLevel; // Costo base por nivel

        if (team.getBalance() < cost) {
            buyer.sendMessage("§cNo hay suficiente dinero en el banco del equipo. Necesitas: §b" + cost + "§c monedas.");
            return false;
        }

        team.setBalance(team.getBalance() - cost);
        team.setLevel(currentLevel + 1);
        buyer.sendMessage("§aHas subido el nivel del equipo a " + (currentLevel + 1) + " por §b" + cost + "§a monedas.");
        return true;
    }

    /**
     * Compra un warp adicional para el equipo.
     */
    public boolean buyWarp(Team team, Player buyer) {
        if (team == null || buyer == null) return false;
        int cost = 5000;

        if (team.getBalance() < cost) {
            buyer.sendMessage("§cNo hay suficiente dinero en el banco del equipo. Necesitas: §b" + cost + "§c monedas.");
            return false;
        }

        team.setBalance(team.getBalance() - cost);
        buyer.sendMessage("§aHas comprado un warp adicional por §b" + cost + "§a monedas.");
        return true;
    }

    /**
     * Compra un miembro adicional para el equipo.
     */
    public boolean buyMemberSlot(Team team, Player buyer) {
        if (team == null || buyer == null) return false;
        int cost = 10000;

        if (team.getBalance() < cost) {
            buyer.sendMessage("§cNo hay suficiente dinero en el banco del equipo. Necesitas: §b" + cost + "§c monedas.");
            return false;
        }

        team.setBalance(team.getBalance() - cost);
        buyer.sendMessage("§aHas comprado un espacio adicional para miembro por §b" + cost + "§a monedas.");
        return true;
    }

    /**
     * Compra un ender chest adicional para el equipo.
     */
    public boolean buyEchest(Team team, Player buyer) {
        if (team == null || buyer == null) return false;
        int cost = 25000;

        if (team.getBalance() < cost) {
            buyer.sendMessage("§cNo hay suficiente dinero en el banco del equipo. Necesitas: §b" + cost + "§c monedas.");
            return false;
        }

        team.setBalance(team.getBalance() - cost);
        buyer.sendMessage("§aHas comprado un ender chest adicional por §b" + cost + "§a monedas.");
        return true;
    }

    /**
     * Obtiene el costo de subir de nivel.
     */
    public int getLevelUpCost(int currentLevel) {
        return 5000 * currentLevel;
    }

    /**
     * Obtiene el costo de un warp adicional.
     */
    public int getWarpCost() {
        return 5000;
    }

    /**
     * Obtiene el costo de un miembro adicional.
     */
    public int getMemberSlotCost() {
        return 10000;
    }

    /**
     * Obtiene el costo de un ender chest adicional.
     */
    public int getEchestCost() {
        return 25000;
    }

    /**
     * Muestra el menú de la tienda al jugador.
     */
    public void showShop(Player player) {
        if (player == null) return;

        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (team == null) {
            player.sendMessage("§cNo estás en un equipo.");
            return;
        }

        player.sendMessage("§6=== §bTienda de Equipo §6§l" + team.getName() + " §6§f ===");
        player.sendMessage("§7Balance del equipo: §b" + team.getBalance() + " monedas");
        player.sendMessage("");
        player.sendMessage("§71. §aSubir nivel - §b" + getLevelUpCost(team.getLevel()) + " monedas");
        player.sendMessage("§72. §aWarp adicional - §b" + getWarpCost() + " monedas");
        player.sendMessage("§73. §aMiembro adicional - §b" + getMemberSlotCost() + " monedas");
        player.sendMessage("§74. §aEnder Chest adicional - §b" + getEchestCost() + " monedas");
        player.sendMessage("");
        player.sendMessage("§7Usa: /team shop buy <numero>");
    }

    /**
     * Procesa una compra en la tienda.
     */
    public boolean buy(Team team, Player buyer, int itemId) {
        if (team == null || buyer == null) return false;

        switch (itemId) {
            case 1:
                return buyLevel(team, buyer);
            case 2:
                return buyWarp(team, buyer);
            case 3:
                return buyMemberSlot(team, buyer);
            case 4:
                return buyEchest(team, buyer);
            default:
                buyer.sendMessage("§cOpción no válida.");
                return false;
        }
    }
}
