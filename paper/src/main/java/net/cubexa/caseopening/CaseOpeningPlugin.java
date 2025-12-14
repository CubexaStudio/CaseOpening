/*
 * Ultimate CaseOpening, a Minecraft plugin by Cubexa Studio
 * Copyright (C) 2025 Cubexa Studio <https://github.com/CubexaStudio>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package net.cubexa.caseopening;

import net.cubexa.caseapi.CaseAPI;
import net.cubexa.caseopening.commands.CaseCommand;
import net.cubexa.caseopening.commands.CaseOpeningCommand;
import net.cubexa.caseopening.commands.GemsCommand;
import net.cubexa.caseopening.commands.StatisticsCommand;
import net.cubexa.caseopening.configs.objects.BedrockFormButton;
import net.cubexa.caseopening.configs.objects.MenuItem;
import net.cubexa.caseopening.configs.values.BedrockAddonConfigValues;
import net.cubexa.caseopening.configs.values.MenuConfigValues;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.configs.values.StorageConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.hooks.BedrockManager;
import net.cubexa.caseopening.hooks.CaseOpeningPlaceholders;
import net.cubexa.caseopening.hooks.LuckPermsManager;
import net.cubexa.caseopening.hooks.VaultManager;
import net.cubexa.caseopening.inventories.InventoryClickListener;
import net.cubexa.caseopening.listeners.CaseBlockListener;
import net.cubexa.caseopening.listeners.CaseBlockSetupChatListener;
import net.cubexa.caseopening.listeners.CaseSetupChatListener;
import net.cubexa.caseopening.listeners.PlayerProtectionListener;
import net.cubexa.caseopening.manager.CaseBlocksManager;
import net.cubexa.caseopening.manager.CaseManager;
import net.cubexa.caseopening.manager.FilesManager;
import net.cubexa.caseopening.storage.Storage;
import net.cubexa.caseopening.storage.StorageFactory;
import net.cubexa.caseopening.storage.types.MySqlStorage;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandMap;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main-Class of the CaseOpening plugin.
 * <p>
 * Handles plugin initialization, command registration, listener registration,
 * hook integration, and addon support.
 */
public final class CaseOpeningPlugin extends JavaPlugin {

    private static volatile CaseOpeningPlugin instance;

    private String pluginVersion;

    private FilesManager filesManager;
    private Debug debug;

    private Storage storage;
    private CaseManager caseManager;

    private boolean bedrockAddonEnabled;

    private final LegacyComponentSerializer legacyComponentSerializer = LegacyComponentSerializer.builder().character('&').extractUrls().build();
    private final NamespacedKey namespacedKey = new NamespacedKey(this, "caseopening-items-management");

    /**
     * {@inheritDoc}
     */
    @Override
    public void onEnable() {
        long start = System.currentTimeMillis();
        instance = this;

        if (!tryPaperClass()) {
            getLogger().severe("This plugin version is developed for Paper and will not work for Spigot");
            getLogger().severe("Please download the version for Spigot on GitHub:  https://github.com/CubexaStudio/CaseOpening/releases");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("(0%) Loading classes and configs...");
        loadClassesAndConfigs();

        getLogger().info("(30%) Registering the CaseAPI service...");
        Bukkit.getServicesManager().register(CaseAPI.class, caseManager, this, ServicePriority.Normal);

        getLogger().info("(40%) Registering the commands...");
        registerCommands();

        getLogger().info("(60%) Registering the listeners...");
        registerListeners();

        getLogger().info("(70%) Registering additional hooks...");
        registerHooks();

        getLogger().info("(90%) Enabling the addons...");
        initBedrockAddon();

        long startDuration = System.currentTimeMillis() - start;
        getLogger().info("(100%) Done! The start took " + startDuration + "ms");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onDisable() {
        storage.closeConnections();
        CaseBlocksManager.removeAllHolograms();
    }



    /**
     * Reloads the plugin configuration and re-initializes all settings.
     * <p>
     * It doesn't work the same as a server reload as this method does not disable and enable the plugin again.
     */
    public void reloadPlugin() {
        Debug.info("The plugin will now be reloaded ...");

        filesManager.reloadConfigs();

        SettingsConfigValues.init(filesManager.getConfig("settings"));

        if (SettingsConfigValues.DEBUG_ENABLED && debug == null) {
            debug = new Debug(SettingsConfigValues.DEBUG_LEVEL);
        }

        if (SettingsConfigValues.PROXY_WIDE_REWARD_BROADCAST_ENABLED && !Bukkit.getMessenger().isOutgoingChannelRegistered(this, "BungeeCord")) {
            Bukkit.getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        }

        MessagesUtil.init(filesManager.getConfig("messages"));
        MenuConfigValues.init(filesManager.getConfig("menus/main-menu"), filesManager.getConfig("menus/case-buy-menu"), filesManager.getConfig("menus/confirm-case-buy-menu"), filesManager.getConfig("menus/case-spin-menu"), filesManager.getConfig("menus/case-preview-menu"));

        registerHooks();
        initBedrockAddon();

        Debug.info("The plugin has been reloaded");
    }

    /**
     * Returns the current instance of the plugin.
     * <p>
     * This provides access to the active {@link CaseOpeningPlugin} singleton.
     *
     * @return The singleton instance of {@link CaseOpeningPlugin}.
     */
    public static CaseOpeningPlugin getInstance() {
        return instance;
    }


    /**
     * Returns the plugin version used by this build.
     * <p>
     * The returned version is automatically suffixed with {@code -Paper} to indicate
     * that this runtime belongs to the Paper-optimized edition of CaseOpening.
     *
     * @return The plugin version including the {@code Paper} identifier.
     */
    public String getPluginVersion() {
        return pluginVersion;
    }

     /**
     * Returns the {@link FilesManager} instance responsible for loading,
     * saving, and managing all configuration files.
     *
     * @return The singleton instance of {@link FilesManager}.
     */
    public FilesManager getFilesManager() {
        return filesManager;
    }

    /**
     * Returns the {@link Debug} instance used for logging debug information.
     * <p>
     * This value may be {@code null} when debugging is disabled in the
     * configuration.
     *
     * @return The {@link Debug} instance or {@code null} if debug mode is disabled.
     */
    public Debug getDebug() {
        return debug;
    }

    /**
     * Returns the active {@link Storage} implementation used for all database
     * operations.
     * <p>
     * Supported storage backends include: SQLite, H2, MySQL/MariaDB, and PostgreSQL.
     *
     * @return The initialized {@link Storage} instance.
     */
    public Storage getStorage() {
        return storage;
    }

    /**
     * Returns the {@link CaseManager} managing all case definitions,
     * caching, and runtime behavior.
     *
     * @return The {@link CaseManager} instance.
     */
    public CaseManager getCaseManager() {
        return caseManager;
    }

    /**
     * Returns whether the Bedrock Addon is disabled.
     * <p>
     * This reflects the state of the Floodgate-based Bedrock support addon.
     *
     * @return {@code true} if the Bedrock Addon is disabled; {@code false} otherwise.
     */
    public boolean isBedrockAddonDisabled() {
        return !bedrockAddonEnabled;
    }

    /**
     * Returns the {@link LegacyComponentSerializer} used for formatting legacy text.
     *
     * @return The {@link LegacyComponentSerializer} instance.
     */
    public LegacyComponentSerializer getLegacyComponentSerializer() {
        return legacyComponentSerializer;
    }

    /**
     * Returns the {@link NamespacedKey} used for identifying CaseOpening
     * items and metadata within the server.
     *
     * @return The {@link NamespacedKey} instance.
     */
    public NamespacedKey getNamespacedKey() {
        return namespacedKey;
    }

    /**
     * Attempts to detect whether the server is running on Paper by checking
     * for a Paper-specific class.
     *
     * @return {@code true} if Paper is detected; {@code false} otherwise.
     */
    private boolean tryPaperClass() {
        try {
            Class.forName("com.destroystokyo.paper.PaperConfig");
            return true;
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return false;
        }
    }

    /**
     * Loads all necessary classes and configuration files.
     * <p>
     * Initializes core components such as {@link FilesManager}, {@link MySqlStorage}, {@link CaseManager}, and {@link Debug}.
     */
    private void loadClassesAndConfigs() {
        pluginVersion = getDescription().getVersion() + "-Paper";

        ConfigurationSerialization.registerClass(MenuItem.class, "menuitem");
        ConfigurationSerialization.registerClass(BedrockFormButton.class, "bedrockbutton");
        filesManager = new FilesManager();

        SettingsConfigValues.init(filesManager.getConfig("settings"));
        if (SettingsConfigValues.DEBUG_ENABLED) {
            debug = new Debug(SettingsConfigValues.DEBUG_LEVEL);
        } else {
            getLogger().warning("We recommend enabling the debug service.");
        }

        StorageConfigValues.init(filesManager.getConfig("storage"));
        MessagesUtil.init(filesManager.getConfig("messages"));
        MenuConfigValues.init(filesManager.getConfig("menus/main-menu"), filesManager.getConfig("menus/case-buy-menu"), filesManager.getConfig("menus/confirm-case-buy-menu"), filesManager.getConfig("menus/case-spin-menu"), filesManager.getConfig("menus/case-preview-menu"));

        storage = StorageFactory.build(StorageConfigValues.STORAGE_TYPE);
        caseManager = new CaseManager();

        Debug.info("Loaded the classes and configs");
    }

    /**
     * Registers all plugin commands based on configuration settings.
     * <p>
     * Commands include {@link CaseOpeningCommand}, {@link CaseCommand}, {@link GemsCommand}, and {@link StatisticsCommand}.
     */
    private void registerCommands() {
        CommandMap commandMap = Bukkit.getCommandMap();
        StringBuilder registeredCommands = new StringBuilder();

        if (SettingsConfigValues.COMMAND_CASEOPENING_ENABLED) {
            commandMap.register(SettingsConfigValues.COMMAND_CASEOPENING_FALLBACK_PREFIX, new CaseOpeningCommand());
            registeredCommands.append("caseopening; ");
        }
        if (SettingsConfigValues.COMMAND_CASE_ENABLED) {
            commandMap.register(SettingsConfigValues.COMMAND_CASE_FALLBACK_PREFIX, new CaseCommand());
            registeredCommands.append("case; ");
        }
        if (SettingsConfigValues.COMMAND_GEMS_ENABLED) {
            commandMap.register(SettingsConfigValues.COMMAND_GEMS_FALLBACK_PREFIX, new GemsCommand());
            registeredCommands.append("gems; ");
        }
        if (SettingsConfigValues.COMMAND_STATISTICS_ENABLED) {
            commandMap.register(SettingsConfigValues.COMMAND_STATISTICS_FALLBACK_PREFIX, new StatisticsCommand());
            registeredCommands.append("statistics");
        }

        Debug.info("Registered the commands: " + registeredCommands.toString().trim());
    }

    /**
     * Registers all event listeners required for the plugin.
     * <p>
     * Listeners include player protection, inventory click, and CaseOpening setup events.
     */
    private void registerListeners() {
        PluginManager pluginManager = Bukkit.getPluginManager();

        pluginManager.registerEvents(new PlayerProtectionListener(), this);
        pluginManager.registerEvents(new InventoryClickListener(), this);
        pluginManager.registerEvents(new CaseBlockListener(), this);
        pluginManager.registerEvents(new CaseSetupChatListener(), this);
        pluginManager.registerEvents(new CaseBlockSetupChatListener(), this);

        if (SettingsConfigValues.PROXY_WIDE_REWARD_BROADCAST_ENABLED) {
            Bukkit.getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        }

        Debug.info("Registered all listeners");
    }

    /**
     * Registers hooks for external plugins such as {@link CaseOpeningPlaceholders}, {@link VaultManager}, and {@link LuckPermsManager}.
     * <p>
     * Only registers hooks if the respective plugins are enabled and properly initialized.
     */
    private void registerHooks() {
        PluginManager pluginManager = Bukkit.getPluginManager();

        if (pluginManager.isPluginEnabled("PlaceholderAPI")) {
            new CaseOpeningPlaceholders();
            getLogger().info("(HOOKS) PlaceholderAPI is enabled and placeholders have been registered");
            Debug.info("(HOOKS) PlaceholderAPI is enabled and placeholders have been registered");
        } else {
            getLogger().info("(HOOKS) PlaceholderAPI is not enabled and no placeholders have been registered");
            Debug.info("(HOOKS) PlaceholderAPI is not enabled and no placeholders have been registered");
        }

        if (pluginManager.isPluginEnabled("Vault")) {
            if (VaultManager.init()) {
                getLogger().info("(HOOKS) Vault is enabled and money rewards can be used");
                Debug.info("(HOOKS) Vault is enabled and money rewards can be used");
            } else {
                getLogger().info("(HOOKS) Vault is enabled but the Economy provider is missing, therefore money rewards cannot be used");
                Debug.info("(HOOKS) Vault is enabled but the Economy provider is missing, therefore money rewards cannot be used");
            }
        } else {
            getLogger().info("(HOOKS) Vault is not enabled and money rewards cannot be used");
            Debug.info("(HOOKS) Vault is not enabled and money rewards cannot be used");
        }

        if (pluginManager.isPluginEnabled("LuckPerms")) {
            if (LuckPermsManager.init()) {
                getLogger().info("(HOOKS) LuckPerms is enabled and permission rewards can be used");
                Debug.info("(HOOKS) LuckPerms is enabled and permission rewards can be used");
            } else {
                getLogger().info("(HOOKS) LuckPerms is enabled but could not be initialized correctly, therefore permission rewards cannot be used");
                Debug.info("(HOOKS) LuckPerms is enabled but could not be initialized correctly, therefore permission rewards cannot be used");
            }
        } else {
            getLogger().info("(HOOKS) LuckPerms is not enabled and permission rewards cannot be used");
            Debug.info("(HOOKS) LuckPerms is not enabled and permission rewards cannot be used");
        }
    }

    /**
     * Initializes the Bedrock addon if it is enabled in configuration.
     * <p>
     * This includes initializing {@link BedrockAddonConfigValues} and {@link BedrockManager}.
     */
    private void initBedrockAddon() {
        PluginManager pluginManager = Bukkit.getPluginManager();

        bedrockAddonEnabled = pluginManager.isPluginEnabled("floodgate") && filesManager.getConfig("addons/bedrock-addon").getBoolean("enabled");
        if (bedrockAddonEnabled) {
            BedrockAddonConfigValues.init(filesManager.getConfig("addons/bedrock-addon"));
            BedrockManager.init();

            getLogger().info("(ADDONS) The Bedrock Addon is now enabled");
            Debug.info("(ADDONS) The Bedrock-Addon is now enabled");
        } else {
            getLogger().info("(ADDONS) The Bedrock Addon is not enabled");
            Debug.info("(ADDONS) The Bedrock Addon is not enabled");
        }
    }
}