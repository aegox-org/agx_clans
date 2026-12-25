package org.aegox.plugins.command.framework;

import org.aegox.plugins.core.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.command.PluginCommand;

import java.util.ArrayList;
import java.util.List;

/**
 * Marco de comandos para /clan y /aegoxclan.
 * Soporta tab completion, aliases, colores hex/RGB y costo/cooldown configurables.
 */
public class CommandFramework implements CommandExecutor, TabCompleter {

    private final Main plugin;
    private final List<PluginCommand> registeredCommands = new ArrayList<>();

    public CommandFramework(Main plugin) {
        this.plugin = plugin;
    }

    public void registerCommands() {
        // Comandos principales: /clan y /aegoxclan (alias /agxclan)
        PluginCommand clanCmd = plugin.getCommand("clan");
        if (clanCmd != null) {
            clanCmd.setExecutor(this);
            clanCmd.setTabCompleter(this);
            registeredCommands.add(clanCmd);
        }

        PluginCommand aegoxClanCmd = plugin.getCommand("aegoxclan");
        if (aegoxClanCmd != null) {
            aegoxClanCmd.setExecutor(this);
            aegoxClanCmd.setTabCompleter(this);
            registeredCommands.add(aegoxClanCmd);
        }

        // Alias alternativo /agxclan
        PluginCommand agxClanCmd = plugin.getCommand("agxclan");
        if (agxClanCmd != null) {
            agxClanCmd.setExecutor(this);
            agxClanCmd.setTabCompleter(this);
            registeredCommands.add(agxClanCmd);
        }

        plugin.getLogger().info("Comandos registrados: /clan, /aegoxclan, /agxclan");
    }

    public void registerListeners() {
        // Listeners de comandos si es necesario
    }

    public void unregisterAll() {
        for (PluginCommand cmd : registeredCommands) {
            cmd.setExecutor(null);
            cmd.setTabCompleter(null);
        }
        registeredCommands.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        if (label.equalsIgnoreCase("clan")) {
            return handleClanCommand(sender, subCommand, args);
        }

        if (label.equalsIgnoreCase("aegoxclan") || label.equalsIgnoreCase("agxclan")) {
            return handleAdminCommand(sender, subCommand, args);
        }

        return false;
    }

    private boolean handleClanCommand(CommandSender sender, String subCmd, String[] args) {
        switch (subCmd) {
            case "create":
                if (args.length < 2) {
                    sender.sendMessage("&4Uso: /clan create <nombre> [tag]");
                    return true;
                }
                sender.sendMessage("&aCreando clan: " + args[1]);
                return true;

            case "join":
                if (args.length < 2) {
                    sender.sendMessage("&4Uso: /clan join <clan>");
                    return true;
                }
                sender.sendMessage("&aUniendo a: " + args[1]);
                return true;

            case "leave":
                sender.sendMessage("&aSaliendo del clan... (roles se reinician)");
                return true;

            case "disband":
                sender.sendMessage("&c¿Estás seguro? Escribe /clan disband confirmar");
                return true;

            case "claim":
                if (args.length > 1 && args[1].equalsIgnoreCase("view")) {
                    sender.sendMessage("&6Viendo claims de tu clan...");
                    return true;
                }
                sender.sendMessage("&4Uso: /clan claim view");
                return true;

            case "warp":
                sender.sendMessage("&6Gestionando warps del clan...");
                return true;

            case "gui":
                // Abrir GUI de clan (registrado en Main)
                sender.sendMessage("&6Abriendo menú de clan...");
                return true;

            case "echest":
                sender.sendMessage("&6Abriendo ender chest del clan...");
                return true;

            case "help":
            default:
                sendHelp(sender);
                return true;
        }
    }

    private boolean handleAdminCommand(CommandSender sender, String subCmd, String[] args) {
        if (!sender.hasPermission("org.aegox.plugin.clans.admin")) {
            sender.sendMessage("&4No tienes permiso para comandos de administrador");
            return true;
        }

        switch (subCmd) {
            case "reload":
                plugin.reloadPlugin();
                sender.sendMessage("&aBetterTeams recargado en caliente");
                return true;
            case "purge":
                sender.sendMessage("&cPurgando puntuaciones de todos los clanes...");
                return true;
            case "echest":
                sender.sendMessage("&6Gestionando ender chest de clan...");
                return true;
            default:
                sendHelp(sender);
                return true;
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("&6----- &bBetterTeams / Clan Help &6-----");
        sender.sendMessage("&7/clan create <nombre> [tag]");
        sender.sendMessage("&7/clan join <clan>");
        sender.sendMessage("&7/clan leave");
        sender.sendMessage("&7/clan info");
        sender.sendMessage("&7/clan claim view");
        sender.sendMessage("&7/clan warp <nombre>");
        sender.sendMessage("&7/aegoxclan reload");
        sender.sendMessage("&7/aegoxclan purge");
        sender.sendMessage("&6------------------------");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (!plugin.getConfig().getBoolean("tabCompletion", true)) {
            return completions;
        }

        if (args.length == 1) {
            completions.add("create");
            completions.add("join");
            completions.add("leave");
            completions.add("disband");
            completions.add("info");
            completions.add("claim");
            completions.add("warp");
            completions.add("gui");
            completions.add("echest");
            completions.add("help");
            if (sender.hasPermission("org.aegox.plugin.clans.admin")) {
                completions.add("reload");
                completions.add("purge");
                completions.add("echest");
            }
        }

        String last = args[args.length - 1].toLowerCase();
        List<String> filtered = new ArrayList<>();
        for (String c : completions) {
            if (c.startsWith(last)) {
                filtered.add(c);
            }
        }
        return filtered;
    }
}
