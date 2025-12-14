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
package net.cubexa.caseopening.manager;

import net.cubexa.caseopening.CaseOpeningPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Manages configuration and template files for the CaseOpening plugin. <br>
 * It ensures all required directories and configuration files exist,
 * loads them into memory, and provides utility methods to access and modify them.
 */
public class FilesManager {

    private final Map<String, ConfigFile> configFiles;
    private final Logger logger;

    /**
     * Creates a new {@link FilesManager}.
     * Initializes required folders, copies missing resources, and loads the default configuration files.
     *
     * @throws RuntimeException If the system fails to create a directory.
     * @throws SecurityException If a security manager denies directory creation.
     */
    public FilesManager() {
        this.configFiles = new HashMap<>();
        this.logger = CaseOpeningPlugin.getInstance().getLogger();

        List.of("./plugins/CaseOpening/storage/", "./plugins/CaseOpening/configs/menus/", "./plugins/CaseOpening/configs/addons/", "./plugins/CaseOpening/templates/").forEach(folderPath -> {
            File folder = new File(folderPath);
            if (!folder.exists()) {
                if (!folder.mkdirs()) {
                    throw new RuntimeException("Couldn't create the folder: " + folderPath);
                }
            }
        });

        configFiles.put("settings", copyResourceIfNotExists("configs/settings.yml", "./plugins/CaseOpening/configs/settings.yml", false, "settings"));
        configFiles.put("storage", copyResourceIfNotExists("configs/storage.yml", "./plugins/CaseOpening/configs/storage.yml", false, "storage"));
        configFiles.put("messages", copyResourceIfNotExists("configs/messages.yml", "./plugins/CaseOpening/configs/messages.yml", false, "messages"));
        configFiles.put("menus/main-menu", copyResourceIfNotExists("configs/main-menu.yml", "./plugins/CaseOpening/configs/menus/main-menu.yml", false, "main-menu"));
        configFiles.put("menus/case-buy-menu", copyResourceIfNotExists("configs/case-buy-menu.yml", "./plugins/CaseOpening/configs/menus/case-buy-menu.yml", false, "case-buy-menu"));
        configFiles.put("menus/confirm-case-buy-menu", copyResourceIfNotExists("configs/confirm-case-buy-menu.yml", "./plugins/CaseOpening/configs/menus/confirm-case-buy-menu.yml", false, "confirm-case-buy-menu"));
        configFiles.put("menus/case-spin-menu", copyResourceIfNotExists("configs/case-spin-menu.yml", "./plugins/CaseOpening/configs/menus/case-spin-menu.yml", false, "case-spin-menu"));
        configFiles.put("menus/case-preview-menu", copyResourceIfNotExists("configs/case-preview-menu.yml", "./plugins/CaseOpening/configs/menus/case-preview-menu.yml", false, "case-preview-menu"));
        configFiles.put("addons/bedrock-addon", copyResourceIfNotExists("configs/bedrock-addon.yml", "./plugins/CaseOpening/configs/addons/bedrock-addon.yml", false, "bedrock-addon"));

        copyResourceIfNotExists("templates/settings_de", "./plugins/CaseOpening/templates/settings_de", true, null);
        copyResourceIfNotExists("templates/messages_de", "./plugins/CaseOpening/templates/messages_de", true, null);
        copyResourceIfNotExists("templates/main-menu_de", "./plugins/CaseOpening/templates/main-menu_de", true, null);
        copyResourceIfNotExists("templates/case-buy-menu_de", "./plugins/CaseOpening/templates/case-buy-menu_de", true, null);
        copyResourceIfNotExists("templates/confirm-case-buy-menu_de", "./plugins/CaseOpening/templates/confirm-case-buy-menu_de", true, null);
        copyResourceIfNotExists("templates/case-spin-menu_de", "./plugins/CaseOpening/templates/case-spin-menu_de", true, null);
        copyResourceIfNotExists("templates/case-preview-menu_de", "./plugins/CaseOpening/templates/case-preview-menu_de", true, null);
        copyResourceIfNotExists("templates/bedrock-addon_de", "./plugins/CaseOpening/templates/bedrock-addon_de", true, null);
    }

    /**
     * Returns a {@link YamlConfiguration} for the given config key.
     *
     * @param key The identifier of the config file.
     * @return The {@link YamlConfiguration} linked to the config key.
     * @throws IllegalArgumentException If the config key is not registered.
     */
    public YamlConfiguration getConfig(String key) {
        return Optional.ofNullable(configFiles.get(key)).map(ConfigFile::getYamlConfig).orElseThrow(() -> new IllegalArgumentException("Config '" + key + "' not found"));
    }

    /**
     * Reloads all configuration files from disk.
     */
    public void reloadConfigs() {
        configFiles.values().forEach(ConfigFile::reload);
    }

    /**
     * Copies a resource from the plugin JAR to a destination if it does not exist.
     *
     * @param resourcePath The path of the resource inside the JAR.
     * @param destination The destination file path on disk.
     * @param isTemplate Whether the resource is a template file.
     * @param configName The config name (used for auto-update in certain cases).
     * @return A {@link ConfigFile} if applicable, or {@code null} if it is a template.
     * @throws RuntimeException If the resource cannot be found in the JAR or if copying the resource fails.
     */
    private ConfigFile copyResourceIfNotExists(String resourcePath, String destination, boolean isTemplate, String configName) {
        File destinationFile = new File(destination);
        if (!destinationFile.exists() || isTemplate) {
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
                if (is == null) {
                    throw new RuntimeException(resourcePath + " was not found (can't open an InputStream)");
                }

                Files.copy(is, destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                return !isTemplate ? new ConfigFile(destinationFile) : null;
            } catch (IOException e) {
                throw new RuntimeException("Failed to copy '" + resourcePath + "' to file '" + destination + "': ", e);
            }
        } else {
            return new ConfigFile(destinationFile);
        }
    }

    /**
     * Represents a wrapper for a YAML configuration file. <br>
     * Provides convenient methods to save and reload the file.
     */
    public static class ConfigFile {

        private final File file;
        private YamlConfiguration config;

        /**
         * Creates a new {@link ConfigFile}.
         *
         * @param file The file to wrap.
         */
        public ConfigFile(File file) {
            this.file = file;
            this.config = YamlConfiguration.loadConfiguration(file);
        }

        /**
         * Returns the underlying file.
         *
         * @return The {@link File}.
         */
        public File getFile() {
            return file;
        }

        /**
         * Returns the loaded YAML configuration.
         *
         * @return The {@link YamlConfiguration}.
         */
        public YamlConfiguration getYamlConfig() {
            return config;
        }

        /**
         * Saves the configuration to disk.
         *
         * @throws RuntimeException If the file cannot be saved.
         */
        public void save() {
            try {
                config.save(file);
            } catch (IOException e) {
                throw new RuntimeException("Could not save config to " + file.getPath(), e);
            }
        }

        /**
         * Reloads the configuration from disk.
         */
        public void reload() {
            this.config = YamlConfiguration.loadConfiguration(file);
        }
    }
}