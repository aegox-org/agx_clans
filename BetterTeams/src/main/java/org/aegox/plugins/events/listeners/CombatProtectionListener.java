package org.aegox.plugins.events.listeners;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

/**
 * Protección contra team-kill cuando disableCombat: true.
 */
public class CombatProtectionListener implements Listener {

    private final Main plugin;

    public CombatProtectionListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!plugin.getConfig().getBoolean("disableCombat", true)) {
            return;
        }

        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player)) {
            return;
        }

        Player damager = (Player) event.getDamager();
        Player victim = (Player) event.getEntity();

        Team teamDamager = plugin.getTeamManager().getPlayerTeam(damager.getUniqueId());
        Team teamVictim = plugin.getTeamManager().getPlayerTeam(victim.getUniqueId());

        if (teamDamager != null && teamDamager.equals(teamVictim)) {
            // Mismo clan: bloquear daño (a menos que PvP interno esté activado)
            if (!teamDamager.isPvpEnabled()) {
                event.setCancelled(true);
                damager.sendMessage("&4No puedes dañar a miembros de tu propio clan");
            }
        }
    }
}
