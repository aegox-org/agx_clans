package org.aegox.plugins.integrations.placeholder;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;

/**
 * Placeholders de PlaceholderAPI para BetterTeams.
 * Formato: %agx_clan_<placeholder>%
 */
public class ClanPlaceholders extends PlaceholderExpansion {

    private final Main plugin;

    public ClanPlaceholders(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "agx_clan";
    }

    @Override
    public String getAuthor() {
        return "aegox";
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public String onPlaceholderRequest(Player player, String params) {
        if (player == null) return "";

        Team team = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
        if (team == null) {
            return switch (params) {
                case "name", "tag", "rank", "balance", "members", "level", "score", "color" -> "";
                default -> null;
            };
        }

        return switch (params) {
            case "name" -> team.getName();
            case "tag" -> team.getTag() != null ? team.getTag() : "";
            case "rank" -> String.valueOf(team.getTeamRank());
            case "balance" -> String.format("%.2f", team.getBalance());
            case "members" -> String.valueOf(team.getMembers().size());
            case "level" -> String.valueOf(team.getLevel());
            case "score" -> String.valueOf(team.getScore());
            case "color" -> team.getColor() != null ? team.getColor().name() : "DEFAULT";
            default -> null;
        };
    }
}
