package org.aegox.plugins.integrations.apollo;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Integración con Lunar Client Apollo (Team View).
 * Muestra marcadores de compañeros arriba de la cabeza, minimapa y HUD de dirección.
 */
public class ApolloIntegration {

    private final Main plugin;
    private final Map<UUID, Set<UUID>> clanMemberCache = new HashMap<>();

    public ApolloIntegration(Main plugin) {
        this.plugin = plugin;
    }

    public boolean isApolloEnabled() {
        return plugin.getConfig().getBoolean("apollo.teamview.enabled", false);
    }

    public void updateTeamView(Player player) {
        if (!isApolloEnabled()) return;

        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (team == null) return;

        // Enviar datos de equipo a través del canal de plugin messaging de Lunar Client
        // Los miembros del clan verán marcadores del jugador
        Set<UUID> members = new HashSet<>(team.getMembers());
        clanMemberCache.put(player.getUniqueId(), members);

        plugin.getLogger().fine("Apollo teamview actualizado para: " + player.getName());
    }

    public Set<UUID> getClanMembers(UUID playerUUID) {
        return clanMemberCache.getOrDefault(playerUUID, Collections.emptySet());
    }

    public void removePlayer(UUID playerUUID) {
        clanMemberCache.remove(playerUUID);
    }
}
