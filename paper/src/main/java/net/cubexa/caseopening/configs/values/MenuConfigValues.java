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
import net.cubexa.caseopening.configs.objects.MenuItem;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.List;

/**
 * Holds the values of menu-related configurations and provides methods to load them.
 */
public class MenuConfigValues {

    public static String MAIN_MENU_TITLE;
    public static int MAIN_MENU_SIZE;
    public static boolean MAIN_MENU_GLASS_ENABLED;
    public static int MAIN_MENU_GLASS_ID;
    public static List<Integer> MAIN_MENU_CASE_SLOTS;
    public static List<String> MAIN_MENU_CASE_ICON_ITEMS_LORE;
    public static List<MenuItem> MAIN_MENU_ITEMS;

    public static String CASE_SPIN_MENU_TITLE;
    public static int CASE_SPIN_MENU_SIZE;
    public static boolean CASE_SPIN_MENU_GLASS_ENABLED;
    public static int CASE_SPIN_MENU_GLASS_ID;
    public static long CASE_SPIN_MENU_SPIN_DURATION_MIN_TICKS;
    public static long CASE_SPIN_MENU_SPIN_DURATION_MAX_TICKS;
    public static String CASE_SPIN_MENU_SOUNDS_WIN;
    public static String CASE_SPIN_MENU_SOUNDS_SPIN;
    public static List<MenuItem> CASE_SPIN_MENU_ITEMS;

    public static String CASE_BUY_MENU_TITLE;
    public static int CASE_BUY_MENU_SIZE;
    public static boolean CASE_BUY_MENU_GLASS_ENABLED;
    public static int CASE_BUY_MENU_GLASS_ID;
    public static List<MenuItem> CASE_BUY_MENU_ITEMS;

    public static String CONFIRM_CASE_BUY_MENU_TITLE;
    public static int CONFIRM_CASE_BUY_MENU_SIZE;
    public static boolean CONFIRM_CASE_BUY_MENU_GLASS_ENABLED;
    public static int CONFIRM_CASE_BUY_MENU_GLASS_ID;
    public static List<MenuItem> CONFIRM_CASE_BUY_MENU_ITEMS;

    public static String CASE_PREVIEW_MENU_TITLE;
    public static int CASE_PREVIEW_MENU_SIZE;
    public static boolean CASE_PREVIEW_MENU_GLASS_ENABLED;
    public static int CASE_PREVIEW_MENU_GLASS_ID;
    public static List<Integer> CASE_PREVIEW_MENU_BLOCKED_SLOTS;
    public static List<String> CASE_PREVIEW_MENU_REWARD_ITEMS_UNLIMITED_LORE;
    public static List<String> CASE_PREVIEW_MENU_REWARD_ITEMS_LIMITED_LORE;
    public static List<MenuItem> CASE_PREVIEW_MENU_ITEMS;

    /**
     * Initializes all menu configuration values from multiple {@link YamlConfiguration} files.
     *
     * @param mainMenuConfig The configuration for the main menu.
     * @param caseBuyMenuConfig The configuration for the case buy menu.
     * @param confirmCaseBuyMenuConfig The configuration for the confirm case buy menu.
     * @param spinMenuConfig The configuration for the case spin menu.
     * @param casePreviewMenuConfig The configuration for the case preview menu.
     */
    @SuppressWarnings("unchecked")
    public static void init(YamlConfiguration mainMenuConfig, YamlConfiguration caseBuyMenuConfig, YamlConfiguration confirmCaseBuyMenuConfig, YamlConfiguration spinMenuConfig, YamlConfiguration casePreviewMenuConfig) {
        LegacyComponentSerializer legacyComponentSerializer = CaseOpeningPlugin.getInstance().getLegacyComponentSerializer();

        MAIN_MENU_TITLE = parseTitle(mainMenuConfig, "<yellow>CaseOpening</yellow>", legacyComponentSerializer);
        MAIN_MENU_SIZE = mainMenuConfig.getInt("size", 54);
        MAIN_MENU_GLASS_ID = mainMenuConfig.getInt("glass-id", 7);
        MAIN_MENU_GLASS_ENABLED = MAIN_MENU_GLASS_ID != -1;
        MAIN_MENU_CASE_SLOTS = mainMenuConfig.getIntegerList("case-slots");
        MAIN_MENU_CASE_ICON_ITEMS_LORE = parseLore(mainMenuConfig.getStringList("case-icon-items.lore"), legacyComponentSerializer);
        MAIN_MENU_ITEMS = (List<MenuItem>) mainMenuConfig.getList("items");

        CASE_BUY_MENU_TITLE = parseTitle(caseBuyMenuConfig, "<yellow>CaseOpening </yellow><gray>» </gray><yellow>Buy cases</yellow>", legacyComponentSerializer);
        CASE_BUY_MENU_SIZE = caseBuyMenuConfig.getInt("size", 54);
        CASE_BUY_MENU_GLASS_ID = caseBuyMenuConfig.getInt("glass-id", 7);
        CASE_BUY_MENU_GLASS_ENABLED = CASE_BUY_MENU_GLASS_ID != -1;
        CASE_BUY_MENU_ITEMS = (List<MenuItem>) caseBuyMenuConfig.getList("items");

        CONFIRM_CASE_BUY_MENU_TITLE = parseTitle(confirmCaseBuyMenuConfig, "<yellow>Buy </yellow>{case_name}", legacyComponentSerializer);
        CONFIRM_CASE_BUY_MENU_SIZE = confirmCaseBuyMenuConfig.getInt("size", 54);
        CONFIRM_CASE_BUY_MENU_GLASS_ID = confirmCaseBuyMenuConfig.getInt("glass-id", 7);
        CONFIRM_CASE_BUY_MENU_GLASS_ENABLED = CONFIRM_CASE_BUY_MENU_GLASS_ID != -1;
        CONFIRM_CASE_BUY_MENU_ITEMS = (List<MenuItem>) confirmCaseBuyMenuConfig.getList("items");

        CASE_SPIN_MENU_TITLE = parseTitle(spinMenuConfig, "{case_name}", legacyComponentSerializer);
        CASE_SPIN_MENU_SIZE = spinMenuConfig.getInt("size", 27);
        CASE_SPIN_MENU_GLASS_ID = spinMenuConfig.getInt("glass-id", 7);
        CASE_SPIN_MENU_GLASS_ENABLED = CASE_SPIN_MENU_GLASS_ID != -1;
        CASE_SPIN_MENU_SPIN_DURATION_MIN_TICKS = spinMenuConfig.getLong("spin-duration.min-ticks", 100);
        CASE_SPIN_MENU_SPIN_DURATION_MAX_TICKS = spinMenuConfig.getLong("spin-duration.max-ticks", 200);
        CASE_SPIN_MENU_SOUNDS_WIN = spinMenuConfig.getString("sounds.win", "entity.player.levelup");
        CASE_SPIN_MENU_SOUNDS_SPIN = spinMenuConfig.getString("sounds.spin", "block.wooden_button.click_on");
        CASE_SPIN_MENU_ITEMS = (List<MenuItem>) spinMenuConfig.getList("items");

        CASE_PREVIEW_MENU_TITLE = parseTitle(casePreviewMenuConfig, "{case_name}", legacyComponentSerializer);
        CASE_PREVIEW_MENU_SIZE = casePreviewMenuConfig.getInt("size", 54);
        CASE_PREVIEW_MENU_GLASS_ID = casePreviewMenuConfig.getInt("glass-id", 7);
        CASE_PREVIEW_MENU_GLASS_ENABLED = CASE_PREVIEW_MENU_GLASS_ID != -1;
        CASE_PREVIEW_MENU_BLOCKED_SLOTS = (List<Integer>) casePreviewMenuConfig.getList("block-slots");
        CASE_PREVIEW_MENU_REWARD_ITEMS_UNLIMITED_LORE = parseLore(casePreviewMenuConfig.getStringList("reward-items.unlimited-lore"), legacyComponentSerializer);
        CASE_PREVIEW_MENU_REWARD_ITEMS_LIMITED_LORE = parseLore(casePreviewMenuConfig.getStringList("reward-items.limited-lore"), legacyComponentSerializer);
        CASE_PREVIEW_MENU_ITEMS = (List<MenuItem>) casePreviewMenuConfig.getList("items");
    }

    /**
     * Parses a menu title from a configuration with support for MiniMessage and legacy formatting.
     *
     * @param config The {@link YamlConfiguration} containing the title.
     * @param def The default title if none is set.
     * @param legacyComponentSerializer The {@link LegacyComponentSerializer} instance for legacy support.
     * @return The parsed title string.
     */
    private static String parseTitle(YamlConfiguration config, String def, LegacyComponentSerializer legacyComponentSerializer) {
        String rawTitle = config.getString("title", def);
        return rawTitle.contains("&") ? MiniMessage.miniMessage().serialize(legacyComponentSerializer.deserialize(rawTitle)) : rawTitle;
    }

    /**
     * Parses a list of lore strings from a configuration with support for MiniMessage and legacy formatting.
     *
     * @param rawLore The raw list of lore strings.
     * @param legacyComponentSerializer The {@link LegacyComponentSerializer} instance for legacy support.
     * @return The parsed list of lore strings.
     */
    private static List<String> parseLore(List<String> rawLore, LegacyComponentSerializer legacyComponentSerializer) {
        return rawLore.stream().map(line -> line.contains("&") ? MiniMessage.miniMessage().serialize(legacyComponentSerializer.deserialize(line)) : line).toList();
    }
}