package org.aegox.plugins.chest.claims;

import org.aegox.plugins.core.Main;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;

/**
 * Protección contra hoppers, pistones y rotura de cofres reclamados.
 */
public class ClaimProtectionListener implements Listener {

    private final Main plugin;
    private final ChestClaimManager claimManager;

    public ClaimProtectionListener(Main plugin, ChestClaimManager claimManager) {
        this.plugin = plugin;
        this.claimManager = claimManager;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getState() instanceof Chest) {
            ClaimedChest claim = claimManager.getClaim(block.getLocation());
            if (claim != null && !claimManager.canOpen(event.getPlayer(), block)) {
                event.setCancelled(true);
                event.getPlayer().sendMessage("&4Este cofre está reclamado por otro clan");
            }
        }
    }

    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent event) {
        for (Block block : event.getBlocks()) {
            if (block.getState() instanceof Chest) {
                ClaimedChest claim = claimManager.getClaim(block.getLocation());
                if (claim != null) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent event) {
        for (Block block : event.getBlocks()) {
            if (block.getState() instanceof Chest) {
                ClaimedChest claim = claimManager.getClaim(block.getLocation());
                if (claim != null) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onHopperMove(InventoryMoveItemEvent event) {
        if (event.getSource() != null && event.getSource().getHolder() instanceof Chest) {
            Block block = ((Chest) event.getSource().getHolder()).getBlock();
            ClaimedChest claim = claimManager.getClaim(block.getLocation());
            if (claim != null) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (event.getInventory().getHolder() instanceof Chest) {
            Block block = ((Chest) event.getInventory().getHolder()).getBlock();
            ClaimedChest claim = claimManager.getClaim(block.getLocation());
            if (claim != null && event.getPlayer() instanceof Player p) {
                if (!claimManager.canOpen(p, block)) {
                    event.setCancelled(true);
                    p.sendMessage("&4Este cofre está reclamado por otro clan");
                }
            }
        }
    }
}
