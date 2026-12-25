package org.aegox.plugins.command.framework;

import org.aegox.plugins.core.Main;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HelpCommand implements CommandExecutor {

    private final Main plugin;

    public HelpCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cEste comando solo puede ser usado por jugadores.");
            return true;
        }

        Player player = (Player) sender;

        player.sendMessage("§6========================================");
        player.sendMessage("§b       AGX CLANS - Ayuda");
        player.sendMessage("§6========================================");
        player.sendMessage("§7");
        player.sendMessage("§7Sitio web: §bwww.aegox.org");
        player.sendMessage("§7Legal: §blegal.aegox.org");
        player.sendMessage("§7Discord: §bdiscord.aegox.org");
        player.sendMessage("§7GitHub: §bhttps://github.com/aegox-org");
        player.sendMessage("§7");
        player.sendMessage("§7Correos:");
        player.sendMessage("§7  Legal: legal@aegox.org");
        player.sendMessage("§7  Soporte: soporte@aegox.org");
        player.sendMessage("§7  Plugin: plugin@aegox.org");
        player.sendMessage("§7  DMCA: dmca@aegox.org");
        player.sendMessage("§7");
        player.sendMessage("§7Este plugin está basado en BetterTeams:");
        player.sendMessage("§7https://github.com/booksaw/BetterTeams");
        player.sendMessage("§7");
        player.sendMessage("§7Comandos disponibles:");
        player.sendMessage("§7  /team create <nombre> [tag]");
        player.sendMessage("§7  /team join <equipo>");
        player.sendMessage("§7/team leave");
        player.sendMessage("§7/team info");
        player.sendMessage("§7/team list");
        player.sendMessage("§7/team warp <nombre>");
        player.sendMessage("§7/team ally <equipo>");
        player.sendMessage("§7/team neutral <equipo>");
        player.sendMessage("§7/aegoxclan reload");
        player.sendMessage("§6========================================");
        return true;
    }
}
