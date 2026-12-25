package org.aegox.plugins.core;

import org.aegox.plugins.team.domain.TeamManager;
import org.aegox.plugins.storage.engine.StorageType;
import org.aegox.plugins.storage.engine.SQLiteStorage;
import org.aegox.plugins.storage.engine.MySQLStorage;
import org.aegox.plugins.storage.engine.MariaDBStorage;
import org.aegox.plugins.command.framework.CommandFramework;
import org.aegox.plugins.permissions.access.PermissionManager;
import org.aegox.plugins.economy.bank.TeamBank;
import org.aegox.plugins.localization.MessageLoader;
import org.aegox.plugins.extensions.api.ExtensionManager;
import org.aegox.plugins.warp.system.WarpManager;
import org.aegox.plugins.chest.claims.ChestClaimManager;
import org.aegox.plugins.enderchest.shared.SharedEnderChest;
import org.aegox.plugins.events.listeners.PlayerJoinListener;
import org.aegox.plugins.events.listeners.CombatProtectionListener;
import org.aegox.plugins.events.listeners.RespawnListener;
import org.aegox.plugins.events.listeners.ChatListener;
import org.aegox.plugins.events.listeners.CustomEventsRegistry;
import org.aegox.plugins.chest.claims.ClaimProtectionListener;
import org.aegox.plugins.enderchest.shared.EnderChestProtectionListener;
import org.aegox.plugins.allies.relations.ClanRelationManager;
import org.aegox.plugins.security.audit.SecurityManager;
import org.aegox.plugins.integrations.placeholder.ClanPlaceholders;
import org.aegox.plugins.integrations.hologram.ClanHologramManager;
import org.aegox.plugins.integrations.apollo.ApolloIntegration;
import org.aegox.plugins.integrations.discord.DiscordWebhookManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.logging.Level;

/**
 * Main class of BetterTeams.
 * Package: org.aegox.plugins.core
 *
 * @author booksaw / aegox
 * @version 5.2.0
 */
public class Main extends JavaPlugin {

    public static Main plugin;

    private ConfigManager configManager;
    private TeamManager teamManager;
    private CommandFramework commandFramework;
    private PermissionManager permissionManager;
    private TeamBank teamBank;
    private MessageLoader messageLoader;
    private ExtensionManager extensionManager;

    private FileConfiguration config;
    private StorageType activeStorage;

    // M8, M10, M12, M13
    private WarpManager warpManager;
    private ChestClaimManager chestClaimManager;
    private SharedEnderChest sharedEnderChest;

    // M15 - Aliados
    private ClanRelationManager clanRelationManager;

    // M19 - Seguridad
    private SecurityManager securityManager;

    // M17 - Integraciones
    private ClanHologramManager hologramManager;
    private ApolloIntegration apolloIntegration;
    private DiscordWebhookManager discordWebhookManager;
    private ClanPlaceholders clanPlaceholders;

    @Override
    public void onLoad() {
        plugin = this;
        configManager = new ConfigManager(this);
        config = configManager.getConfig();

        // Cargar configuración de almacenamiento
        String storageName = config.getString("storageType", "SQLITE");
        activeStorage = StorageType.fromString(storageName);

        getLogger().info("BetterTeams cargando con almacenamiento: " + activeStorage);
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("roles.yml", false);
        saveResource("messages.yml", false);

        configManager.reload();
        config = configManager.getConfig();

        // Inicializar almacenamiento
        initializeStorage();

        // Inicializar gestores de negocio
        teamManager = new TeamManager(this);
        permissionManager = new PermissionManager(this);
        teamBank = new TeamBank(this);
        messageLoader = new MessageLoader(this);
        commandFramework = new CommandFramework(this);
        extensionManager = new ExtensionManager(this);

        // M10 - Warps
        warpManager = new WarpManager(this);

        // M12 - Claims de cofres
        chestClaimManager = new ChestClaimManager(this);

        // M13 - Ender Chest compartido
        sharedEnderChest = new SharedEnderChest(this);

        // M15 - Aliados
        clanRelationManager = new ClanRelationManager(this);

        // M19 - Seguridad
        securityManager = new SecurityManager(this);

        // M17 - Integraciones
        hologramManager = new ClanHologramManager(this);
        apolloIntegration = new ApolloIntegration(this);
        discordWebhookManager = new DiscordWebhookManager(this);
        clanPlaceholders = new ClanPlaceholders(this);

        // Registrar comandos y listeners
        commandFramework.registerCommands();
        commandFramework.registerListeners();

        // M8 - Registrar listeners de eventos
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CombatProtectionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new RespawnListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ChatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ClaimProtectionListener(this, chestClaimManager), this);
        Bukkit.getPluginManager().registerEvents(new EnderChestProtectionListener(this, sharedEnderChest), this);

        // Registro de eventos personalizados
        CustomEventsRegistry customEvents = new CustomEventsRegistry(this);

        // Inicializar extensiones
        extensionManager.initializeExtensions();

        // Métricas bStats
        setupMetrics();

        getLogger().info("BetterTeams v" + getDescription().getVersion() + " habilitado correctamente.");
    }

    @Override
    public void onDisable() {
        if (extensionManager != null) {
            extensionManager.unloadExtensions();
        }

        if (teamManager != null) {
            teamManager.shutdown();
        }

        if (commandFramework != null) {
            commandFramework.unregisterAll();
        }

        Bukkit.getScheduler().cancelTasks(this);
        getLogger().info("BetterTeams deshabilitado.");
    }

    /**
     * Recarga en caliente sin reiniciar el servidor.
     */
    public void reloadPlugin() {
        getLogger().info("Recargando BetterTeams en caliente...");

        onDisable();
        reloadConfig();
        configManager.reload();
        config = configManager.getConfig();

        initializeStorage();
        teamManager = new TeamManager(this);
        permissionManager = new PermissionManager(this);
        teamBank = new TeamBank(this);
        messageLoader = new MessageLoader(this);
        commandFramework = new CommandFramework(this);
        extensionManager = new ExtensionManager(this);

        commandFramework.registerCommands();
        commandFramework.registerListeners();
        extensionManager.initializeExtensions();

        getLogger().info("BetterTeams recargado correctamente.");
    }

    private void initializeStorage() {
        switch (activeStorage) {
            case MYSQL:
                teamManager.setStorage(new MySQLStorage(config));
                break;
            case MARIADB:
                teamManager.setStorage(new MariaDBStorage(config));
                break;
            case SQLITE:
            default:
                File dbFile = new File(getDataFolder(), "teams.db");
                teamManager.setStorage(new SQLiteStorage(dbFile));
                break;
        }
        teamManager.loadTeams();
    }

    private void setupMetrics() {
        try {
            Class<?> metricsClass = Class.forName("org.bstats.bukkit.Metrics");
            Object metrics = metricsClass.getConstructor(JavaPlugin.class, int.class).newInstance(this, 7855);
            getLogger().info("bStats inicializado.");
        } catch (Exception e) {
            getLogger().warning("No se pudo inicializar bStats: " + e.getMessage());
        }
    }

    // Getters estáticos y de instancia

    public static Main getPlugin() {
        return plugin;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    @NotNull
    public FileConfiguration getConfig() {
        return config;
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }

    public CommandFramework getCommandFramework() {
        return commandFramework;
    }

    public PermissionManager getPermissionManager() {
        return permissionManager;
    }

    public TeamBank getTeamBank() {
        return teamBank;
    }

    public MessageLoader getMessageLoader() {
        return messageLoader;
    }

    public ExtensionManager getExtensionManager() {
        return extensionManager;
    }

    public StorageType getActiveStorage() {
        return activeStorage;
    }

    // M10 - Warps
    public WarpManager getWarpManager() {
        return warpManager;
    }

    // M12 - Claims
    public ChestClaimManager getChestClaimManager() {
        return chestClaimManager;
    }

    // M13 - Ender Chest
    public SharedEnderChest getSharedEnderChest() {
        return sharedEnderChest;
    }

    // M15 - Aliados
    public ClanRelationManager getClanRelationManager() {
        return clanRelationManager;
    }

    // M19 - Seguridad
    public SecurityManager getSecurityManager() {
        return securityManager;
    }

    // M17 - Integraciones
    public ClanHologramManager getHologramManager() {
        return hologramManager;
    }

    public ApolloIntegration getApolloIntegration() {
        return apolloIntegration;
    }

    public DiscordWebhookManager getDiscordWebhookManager() {
        return discordWebhookManager;
    }

    public ClanPlaceholders getClanPlaceholders() {
        return clanPlaceholders;
    }
}
