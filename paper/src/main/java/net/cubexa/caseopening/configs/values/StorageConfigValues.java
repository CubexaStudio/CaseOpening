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
package net.cubexa.caseopening.configs.values;

import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Holds storage configuration values and provides methods to load them.
 */
public class StorageConfigValues {

    public static String STORAGE_TYPE;
    public static String SERVER_ID;
    public static int MAX_CONNECTIONS;

    public static String H2_USERNAME;
    public static String H2_PASSWORD;

    public static String EXTERNAL_DATABASE_IP;
    public static int EXTERNAL_DATABASE_PORT;
    public static String EXTERNAL_DATABASE_DATABASE;
    public static String EXTERNAL_DATABASE_USERNAME;
    public static String EXTERNAL_DATABASE_PASSWORD;
    public static boolean EXTERNAL_DATABASE_USE_SSL;

    public static boolean ADVANCED_SETTINGS_ENABLED;
    public static int ADVANCED_SETTINGS_MIN_IDLE;
    public static int ADVANCED_SETTINGS_IDLE_TIMEOUT;
    public static int ADVANCED_SETTINGS_MAX_LIFETIME;
    public static int ADVANCED_SETTINGS_CONNECTION_TIMEOUT;
    public static String ADVANCED_SETTINGS_CONNECTION_TEST_QUERY;
    public static int ADVANCED_SETTINGS_VALIDATION_TIMEOUT;
    public static int ADVANCED_SETTINGS_LEAK_DETECTION_THRESHOLD;
    public static boolean ADVANCED_SETTINGS_CACHE_PREPARED_STATEMENTS;
    public static int ADVANCED_SETTINGS_PREPARED_STATEMENTS_CACHE;
    public static int ADVANCED_SETTINGS_PREPARED_STATEMENTS_CACHE_SQL_LIMIT;

    /**
     * Initializes all storage configuration values from a {@link YamlConfiguration}.
     *
     * @param storageConfig The storage configuration to load values from.
     */
    public static void init(YamlConfiguration storageConfig) {
        STORAGE_TYPE = storageConfig.getString("type", "h2");
        SERVER_ID = storageConfig.getString("server-id", "Server123");
        MAX_CONNECTIONS = storageConfig.getInt("max-connections", 3);

        EXTERNAL_DATABASE_IP = storageConfig.getString("external-database.ip", "127.0.0.1");
        EXTERNAL_DATABASE_PORT = storageConfig.getInt("external-database.port", 3306);
        EXTERNAL_DATABASE_DATABASE = storageConfig.getString("external-database.database", "caseopening");
        EXTERNAL_DATABASE_USERNAME = storageConfig.getString("external-database.username", "caseopening");
        EXTERNAL_DATABASE_PASSWORD = storageConfig.getString("external-database.password", "");
        EXTERNAL_DATABASE_USE_SSL = storageConfig.getBoolean("external-database.use-ssl", false);

        H2_USERNAME = storageConfig.getString("h2.username", "sa");
        H2_PASSWORD = storageConfig.getString("h2.password", "");

        ADVANCED_SETTINGS_ENABLED = storageConfig.getBoolean("advanced-settings.enabled", false);
        ADVANCED_SETTINGS_MIN_IDLE = storageConfig.getInt("advanced-settings.min-idle", 1);
        ADVANCED_SETTINGS_IDLE_TIMEOUT = storageConfig.getInt("advanced-settings.idle-timeout", 600000);
        ADVANCED_SETTINGS_MAX_LIFETIME = storageConfig.getInt("advanced-settings.max-lifetime", 1800000);
        ADVANCED_SETTINGS_CONNECTION_TIMEOUT = storageConfig.getInt("advanced-settings.connection-timeout", 10000);
        ADVANCED_SETTINGS_CONNECTION_TEST_QUERY = storageConfig.getString("advanced-settings.connection-test-query", "SELECT 1");
        ADVANCED_SETTINGS_VALIDATION_TIMEOUT = storageConfig.getInt("advanced-settings.validation-timeout", 3000);
        ADVANCED_SETTINGS_LEAK_DETECTION_THRESHOLD = storageConfig.getInt("advanced-settings.leak-detection-threshold", 0);
        ADVANCED_SETTINGS_CACHE_PREPARED_STATEMENTS = storageConfig.getBoolean("advanced-settings.cache-prepared-statements", true);
        ADVANCED_SETTINGS_PREPARED_STATEMENTS_CACHE = storageConfig.getInt("advanced-settings.prepared-statements-cache", 25);
        ADVANCED_SETTINGS_PREPARED_STATEMENTS_CACHE_SQL_LIMIT = storageConfig.getInt("advanced-settings.prepared-statements-cache-sql-limit", 2048);
    }
}