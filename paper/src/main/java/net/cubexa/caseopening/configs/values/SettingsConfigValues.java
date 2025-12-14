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

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.utils.messages.TextFormatUtil;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds all plugin settings from the main configuration and provides methods to load them.
 */
public class SettingsConfigValues {

    private static LegacyComponentSerializer legacyComponentSerializer;

    public static boolean DEBUG_ENABLED;
    public static int DEBUG_LEVEL;
    public static boolean DEBUG_WITH_CONFIGS;

    public static boolean UPDATE_NOTIFICATIONS_ENABLED;
    public static String UPDATE_NOTIFICATIONS_PERMISSION;

    public static String GEMS_NAME_SINGULAR;
    public static String GEMS_NAME_PLURAL;

    public static boolean COMMAND_CASEOPENING_ENABLED;
    public static List<String> COMMAND_CASEOPENING_NAMES;
    public static String COMMAND_CASEOPENING_FALLBACK_PREFIX;
    public static String COMMAND_CASEOPENING_DESCRIPTION;
    public static String COMMAND_CASEOPENING_USAGE;
    public static String COMMAND_CASEOPENING_PERMISSION;

    public static boolean COMMAND_CASE_ENABLED;
    public static List<String> COMMAND_CASE_NAMES;
    public static String COMMAND_CASE_FALLBACK_PREFIX;
    public static String COMMAND_CASE_DESCRIPTION;
    public static String COMMAND_CASE_USAGE;
    public static String COMMAND_CASE_PERMISSION;

    public static boolean COMMAND_GEMS_ENABLED;
    public static List<String> COMMAND_GEMS_NAMES;
    public static String COMMAND_GEMS_FALLBACK_PREFIX;
    public static String COMMAND_GEMS_DESCRIPTION;
    public static String COMMAND_GEMS_USAGE;
    public static String COMMAND_GEMS_ADMIN_PERMISSION;
    public static String COMMAND_GEMS_PLAYER_PERMISSION;

    public static boolean COMMAND_STATISTICS_ENABLED;
    public static List<String> COMMAND_STATISTICS_NAMES;
    public static String COMMAND_STATISTICS_FALLBACK_PREFIX;
    public static String COMMAND_STATISTICS_DESCRIPTION;
    public static String COMMAND_STATISTICS_USAGE;
    public static String COMMAND_STATISTICS_PERMISSION;

    public static int CASE_OPENING_NEEDED_FREE_SLOTS;
    public static boolean CASE_PREVIEW_HIDE_NOT_AVAILABLE_REWARDS;

    public static int CASE_BLOCKS_PARTICLE_TICK_INTERVAL;
    public static boolean CASE_BLOCKS_MOBILE_ENABLED;
    public static String CASE_BLOCKS_MOBILE_ITEM_MATERIAL;
    public static boolean CASE_BLOCKS_MOBILE_ITEM_GLOWING;
    public static String CASE_BLOCKS_MOBILE_ITEM_DISPLAY_NAME;
    public static List<String> CASE_BLOCKS_MOBILE_ITEM_LORE;
    public static String CASE_BLOCKS_MOBILE_BLOCK_MATERIAL;
    public static List<String> CASE_BLOCKS_MOBILE_BLOCK_HOLOGRAM;

    public static Map<String, AlternativeCaseReward> ALTERNATIVE_CASE_REWARDS;

    public static boolean DIRECTLY_BUY_CASE_ENABLED;
    public static boolean DIRECTLY_BUY_CASE_WITH_CONFIRM_MENU;

    public static boolean PROXY_WIDE_REWARD_BROADCAST_ENABLED;

    public static int PLACEHOLDER_API_CACHE_DURATION;

    /**
     * Initializes all settings values from a {@link YamlConfiguration}.
     *
     * @param settingsConfig The settings configuration to load values from.
     */
    public static void init(YamlConfiguration settingsConfig) {
        legacyComponentSerializer = CaseOpeningPlugin.getInstance().getLegacyComponentSerializer();

        DEBUG_ENABLED = settingsConfig.getBoolean("debug.enabled", false);
        DEBUG_LEVEL = settingsConfig.getInt("debug.level", 1);
        DEBUG_WITH_CONFIGS = settingsConfig.getBoolean("debug.with-configs", false);

        UPDATE_NOTIFICATIONS_ENABLED = settingsConfig.getBoolean("update-notifications.enabled", true);
        UPDATE_NOTIFICATIONS_PERMISSION = settingsConfig.getString("update-notifications.permission", "caseopening.admin.updates");

        GEMS_NAME_SINGULAR = settingsConfig.getString("gems.name.singular", "gem");
        GEMS_NAME_PLURAL = settingsConfig.getString("gems.name.plural", "gems");

        COMMAND_CASEOPENING_ENABLED = settingsConfig.getBoolean("commands.caseopening.enabled", true);
        COMMAND_CASEOPENING_NAMES = settingsConfig.getStringList("commands.caseopening.names");
        COMMAND_CASEOPENING_FALLBACK_PREFIX = settingsConfig.getString("commands.caseopening.fallback-prefix", "caseopening");
        COMMAND_CASEOPENING_DESCRIPTION = settingsConfig.getString("commands.caseopening.description", "Manage the CaseOpening plugin");
        COMMAND_CASEOPENING_USAGE = settingsConfig.getString("commands.caseopening.usage", "/caseopening [debug / base64]");
        COMMAND_CASEOPENING_PERMISSION = settingsConfig.getString("commands.caseopening.permission", "caseopening.admin");

        COMMAND_CASE_ENABLED = settingsConfig.getBoolean("commands.cases.enabled", true);
        COMMAND_CASE_NAMES = settingsConfig.getStringList("commands.cases.names");
        COMMAND_CASE_FALLBACK_PREFIX = settingsConfig.getString("commands.cases.fallback-prefix", "caseopening");
        COMMAND_CASE_DESCRIPTION = settingsConfig.getString("commands.cases.description", "Manage the cases or the case blocks");
        COMMAND_CASE_USAGE = settingsConfig.getString("commands.cases.usage", "/case <help / create / delete / add-reward / add-block / remove-block / give-mobile>");
        COMMAND_CASE_PERMISSION = settingsConfig.getString("commands.cases.permission", "caseopening.admin.cases");

        COMMAND_GEMS_ENABLED = settingsConfig.getBoolean("commands.gems.enabled", true);
        COMMAND_GEMS_NAMES = settingsConfig.getStringList("commands.gems.names");
        COMMAND_GEMS_FALLBACK_PREFIX = settingsConfig.getString("commands.gems.fallback-prefix", "caseopening");
        COMMAND_GEMS_DESCRIPTION = settingsConfig.getString("commands.gems.description", "Check how many gems you have or manage another player's gems");
        COMMAND_GEMS_USAGE = settingsConfig.getString("commands.gems.usage", "/gems [set / add / remove]");
        COMMAND_GEMS_ADMIN_PERMISSION = settingsConfig.getString("commands.gems.permission.admin", "caseopening.admin.gems");
        COMMAND_GEMS_PLAYER_PERMISSION = settingsConfig.getString("commands.gems.permission.player", "caseopening.player.gems");

        COMMAND_STATISTICS_ENABLED = settingsConfig.getBoolean("commands.statistics.enabled", true);
        COMMAND_STATISTICS_NAMES = settingsConfig.getStringList("commands.statistics.names");
        COMMAND_STATISTICS_FALLBACK_PREFIX = settingsConfig.getString("commands.statistics.fallback-prefix", "caseopening");
        COMMAND_STATISTICS_DESCRIPTION = settingsConfig.getString("commands.statistics.description", "Check out the statistics regarding the case opening of other players or the server");
        COMMAND_STATISTICS_USAGE = settingsConfig.getString("commands.statistics.usage", "/statistics [PLAYER]");
        COMMAND_STATISTICS_PERMISSION = settingsConfig.getString("commands.statistics.permission", "caseopening.admin.statistics");

        CASE_BLOCKS_PARTICLE_TICK_INTERVAL = settingsConfig.getInt("case-blocks.particle-tick-interval", 10);
        CASE_BLOCKS_MOBILE_ENABLED = settingsConfig.getBoolean("case-blocks.mobile.enabled", false);
        CASE_BLOCKS_MOBILE_ITEM_MATERIAL = settingsConfig.getString("case-blocks.mobile.item.material", "CHEST").toUpperCase();
        CASE_BLOCKS_MOBILE_ITEM_GLOWING = settingsConfig.getBoolean("case-blocks.mobile.item.glowing", true);
        CASE_BLOCKS_MOBILE_ITEM_DISPLAY_NAME = parseItemName(settingsConfig.getString("case-blocks.mobile.item.display-name", "<yellow>Mobile CaseOpening</yellow>"));
        CASE_BLOCKS_MOBILE_ITEM_LORE = parseList(settingsConfig.getStringList("case-blocks.mobile.item.lore"));
        CASE_BLOCKS_MOBILE_BLOCK_MATERIAL = settingsConfig.getString("case-blocks.mobile.block.material", "BARRIER");
        CASE_BLOCKS_MOBILE_BLOCK_HOLOGRAM = parseList(settingsConfig.getStringList("case-blocks.mobile.block.hologram"));

        CASE_OPENING_NEEDED_FREE_SLOTS = settingsConfig.getInt("case-opening.needed-free-slots", 3);
        CASE_PREVIEW_HIDE_NOT_AVAILABLE_REWARDS = settingsConfig.getBoolean("case-preview.hide-not-available-rewards", true);

        ALTERNATIVE_CASE_REWARDS = new HashMap<>();
        ConfigurationSection alternativeRewardsSection = settingsConfig.getConfigurationSection("alternative-case-rewards");
        if (alternativeRewardsSection != null) {
            for (String caseId : alternativeRewardsSection.getKeys(false)) {
                String type = alternativeRewardsSection.getString(caseId + ".type");
                String value = alternativeRewardsSection.getString(caseId + ".value");
                String message = alternativeRewardsSection.getString(caseId + ".message");
                if (type == null || value == null || message == null) {
                    continue;
                }
                ALTERNATIVE_CASE_REWARDS.put(caseId, new AlternativeCaseReward(type, value, message));
            }
        }

        DIRECTLY_BUY_CASE_ENABLED = settingsConfig.getBoolean("directly-buy-case.enabled", false);
        DIRECTLY_BUY_CASE_WITH_CONFIRM_MENU = settingsConfig.getBoolean("directly-buy-case.with-confirm-menu", true);

        PROXY_WIDE_REWARD_BROADCAST_ENABLED = settingsConfig.getBoolean("proxy-wide-reward-broadcast.enabled", false);

        PLACEHOLDER_API_CACHE_DURATION = settingsConfig.getInt("placeholder-api.cache-duration", 10000);

        TextFormatUtil.init(settingsConfig);
    }

    /**
     * Parses an item name string with support for MiniMessage formatting.
     *
     * @param rawName The raw item name.
     * @return The formatted item name.
     */
    private static String parseItemName(String rawName) {
        return rawName.contains("&") ? MiniMessage.miniMessage().serialize(legacyComponentSerializer.deserialize(rawName)) : rawName;
    }

    /**
     * Parses a list of strings with support for MiniMessage formatting.
     *
     * @param rawLore The raw list of strings.
     * @return The formatted list of strings.
     */
    private static List<String> parseList(List<String> rawLore) {
        return rawLore.stream().map(line -> line.contains("&") ? MiniMessage.miniMessage().serialize(legacyComponentSerializer.deserialize(line)) : line).toList();
    }

    /**
     * Represents an alternative case reward with type, value and a message.
     *
     * @param type The type of the reward.
     * @param value The value of the reward.
     * @param message The message shown when the reward is received.
     */
    public record AlternativeCaseReward(String type, String value, String message) {

        public AlternativeCaseReward(String type, String value, String message) {
            this.type = type;
            this.value = value;
            this.message = message.contains("&") ? MiniMessage.miniMessage().serialize(legacyComponentSerializer.deserialize(message)) : message;
        }
    }
}