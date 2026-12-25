package org.aegox.plugins.home.anchor;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Hogar de equipo y sistema de anclaje de respawn.
 */
public class TeamHome {

    private final Main plugin;

    public TeamHome(Main plugin) {
        this.plugin = plugin;
    }

    public void setHome(Team team, Location location) {
        team.setHome(location);
        plugin.getLogger().info("Hogar establecido para equipo: " + team.getName());
    }

    public void teleportToHome(Player player, Team team) {
        Location home = team.getHome();
        if (home == null) {
            player.sendMessage("&4Tu equipo no tiene hogar establecido");
            return;
        }

        int delay = plugin.getConfig().getInt("tpDelay", 0);
        if (delay > 0) {
            player.sendMessage("&6Espera &b" + delay + "&6 segundos para teletransportarte");
            new BukkitRunnable() {
                int seconds = delay;
                @Override
                public void run() {
                    if (seconds <= 0) {
                        player.teleport(home);
                        player.sendMessage("&6Teletransportado al hogar del equipo");
                        cancel();
                        return;
                    }
                    player.sendMessage("&6" + seconds + "...");
                    seconds--;
                }
            }.runTaskTimer(plugin, 0L, 20L);
        } else {
            player.teleport(home);
            player.sendMessage("&6Teletransportado al hogar del equipo");
        }
    }

    public boolean isAnchored(Team team) {
        // Verifica si el equipo tiene anclaje activado
        return team.getStorage() != null; // Placeholder
    }
}
