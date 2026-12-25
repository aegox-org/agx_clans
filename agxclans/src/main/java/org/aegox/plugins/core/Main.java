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
import org.aegox.plugins.home.HomeManager;
import org.aegox.plugins.spawn.SpawnManager;
import org.aegox.plugins.essentials.EssentialsManager;
import org.aegox.plugins.chat.ChatManager;
import org.aegox.plugins.nick.NickManager;
import org.aegox.plugins.afk.AfkManager;
import org.aegox.plugins.war.WarManager;
import org.aegox.plugins.shop.TeamShop;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.logging.Level;

/**
 * Main class of BetterTeams / AGX Clans.
 * Paquete: org.aegox.plugins.core
 *
 * @author booksaw / aegox
 * @version 5.3.0
 */
public class Main extends JavaPlugin {

    public static Main plugin;

    // Core managers
    private ConfigManager configManager;
    private TeamManager teamManager;
    private CommandFramework commandFramework;
    private PermissionManager permissionManager;
    private TeamBank teamBank;
    private MessageLoader messageLoader;
    private ExtensionManager extensionManager;

    // Storage
    private FileConfiguration config;
    private StorageType activeStorage;

    // M8, M10, M12, M13
    private WarpManager warpManager;
    private ChestClaimManager chestClaimManager;
    private SharedEnderChest sharedEnderChest;

    // M15 - Allies
    private ClanRelationManager clanRelationManager;

    // M19 - Security
    private SecurityManager securityManager;

    // M17 - Integrations
    private ClanHologramManager hologramManager;
    private ApolloIntegration apolloIntegration;
    private DiscordWebhookManager discordWebhookManager;
    private ClanPlaceholders clanPlaceholders;

    // M21 - Home & Spawn & Essentials & Chat & Nick & Afk & War & Shop
    private HomeManager homeManager;
    private SpawnManager spawnManager;
    private EssentialsManager essentialsManager;
    private ChatManager chatManager;
    private NickManager nickManager;
    private AfkManager afkManager;
    private WarManager warManager;
    private TeamShop teamShop;

    @Override
    public void onLoad() {
        plugin = this;
        configManager = new ConfigManager(this);
        config = configManager.getConfig();

        String storageName = config.getString("storageType", "SQLITE");
        activeStorage = StorageType.fromString(storageName);

        getLogger().info("AGX Clans cargando con almacenamiento: " + activeStorage);
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("roles.yml", false);
        saveResource("messages.yml", false);

        configManager.reload();
        config = configManager.getConfig();

        initializeStorage();

        // Initialize core managers
        teamManager = new TeamManager(this);
        permissionManager = new PermissionManager(this);
        teamBank = new TeamBank(this);
        messageLoader = new MessageLoader(this);
        commandFramework = new CommandFramework(this);
        extensionManager = new ExtensionManager(this);

        // M8-M13: Warps, Claims, Ender Chest
        warpManager = new WarpManager(this);
        chestClaimManager = new ChestClaimManager(this);
        sharedEnderChest = new SharedEnderChest(this);

        // M15: Allies
        clanRelationManager = new ClanRelationManager(this);

        // M19: Security
        securityManager = new SecurityManager(this);

        // M17: Integrations
        hologramManager = new ClanHologramManager(this);
        apolloIntegration = new ApolloIntegration(this);
        discordWebhookManager = new DiscordWebhookManager();
        clanPlaceholders = new ClanPlaceholders(this);

        // M21: Additional features
        homeManager = new HomeManager(this);
        spawnManager = new SpawnManager(this);
        essentialsManager = new EssentialsManager(this);
        chatManager = new ChatManager(this);
        nickManager = new NickManager(this);
        afkManager = new AfkManager(this);
        warManager = new WarManager(this);
        teamShop = new TeamShop(this);

        // Register commands and listeners
        commandFramework.registerCommands();
        commandFramework.registerListeners();

        // Register Bukkit event listeners
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CombatProtectionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new RespawnListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ChatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ClaimProtectionListener(this, chestClaimManager), this);
        Bukkit.getPluginManager().registerEvents(new EnderChestProtectionListener(this, sharedEnderChest), this);

        CustomEventsRegistry customEvents = new CustomEventsRegistry(this);

        // Initialize extensions
        extensionManager.initializeExtensions();

        setupMetrics();

        getLogger().info("AGX Clans v" + getDescription().getVersion() + " habilitado correctamente.");
        getLogger().info("Extensiones cargadas: " + extensionManager.getExtensions().size());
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
        getLogger().info("AGX Clans deshabilitado.");
    }

    public void reloadPlugin() {
        getLogger().info("Recargando AGX Clans en caliente...");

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

        getLogger().info("AGX Clans recargado correctamente.");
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

    // ============ Getters ==========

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

    // M8-M13
    public WarpManager getWarpManager() {
        return warpManager;
    }

    public ChestClaimManager getChestClaimManager() {
        return chestClaimManager;
    }

    public SharedEnderChest getSharedEnderChest() {
        return sharedEnderChest;
    }

    // M15
    public ClanRelationManager getClanRelationManager() {
        return clanRelationManager;
    }

    // M19
    public SecurityManager getSecurityManager() {
        return securityManager;
    }

    // M17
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

    // M21
    public HomeManager getHomeManager() {
        return homeManager;
    }

    public SpawnManager getSpawnManager() {
        return spawnManager;
    }

    public EssentialsManager getEssentialsManager() {
        return essentialsManager;
    }

    public ChatManager getChatManager() {
        return chatManager;
    }

    public NickManager getNickManager() {
        return nickManager;
    }

    public AfkManager getAfkManager() {
        return afkManager;
    }

    public WarManager getWarManager() {
        return warManager;
    }

    public TeamShop getTeamShop() {
        return teamShop;
    }
}
