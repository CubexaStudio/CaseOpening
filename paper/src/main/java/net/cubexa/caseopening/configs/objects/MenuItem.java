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
package net.cubexa.caseopening.configs.objects;

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.players.PlayerData;
import net.cubexa.caseopening.utils.itemstack.ItemBuilder;
import net.cubexa.caseopening.utils.messages.TextFormatUtil;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Represents a menu item with customizable properties such as slot, action, permission, display name, lore, and appearance.
 */
@SerializableAs("menuitem")
public class MenuItem implements ConfigurationSerializable {

    private final Map<String, Object> map;
    private final LegacyComponentSerializer legacyComponentSerializer;

    private final List<Integer> slots;
    private final String action;
    private final String permission;
    private final boolean onlyAppearAfterFinish;
    private final boolean onlyAppearIfPageExists;
    private final boolean appearInDirectCaseBlocks;

    private final String displayName;
    private final List<String> lore;

    private final ItemBuilder itemBuilder;

    /**
     * Constructs a {@link MenuItem} from a configuration map.
     *
     * @param config The map containing serialized values for this menu item.
     */
    public MenuItem(Map<String, Object> config) {
        this.map = config;
        this.legacyComponentSerializer = CaseOpeningPlugin.getInstance().getLegacyComponentSerializer();

        this.slots = getSlotsList();
        this.action = getString("action", "null");
        this.permission = getString("required-permission", null);
        this.onlyAppearAfterFinish = getBoolean("only-appear-after-finish", false);
        this.onlyAppearIfPageExists = getBoolean("only-appear-if-page-exists", true);
        this.appearInDirectCaseBlocks = getBoolean("appear-in-direct-case-blocks", true);

        this.displayName = deserialize(getString("name", "<red>null</red>"));
        this.lore = getLore().stream().map(this::deserialize).toList();

        this.itemBuilder = buildItem();
    }

    /**
     * Returns the slots of this menu item.
     *
     * @return The slots as a {@link List}.
     */
    public List<Integer> getSlots() {
        return slots;
    }

    /**
     * Returns the action string associated with this menu item.
     *
     * @return The action.
     */
    public String getAction() {
        return action;
    }

    /**
     * Checks if the given {@link Player} has the required permission for this menu item.
     *
     * @param player The player to check permissions for.
     * @return {@code true} if no permission is required or the player has the permission; {@code false} otherwise.
     */
    public boolean hasRequiredPermission(Player player) {
        return permission == null || player.hasPermission(permission);
    }

    /**
     * Returns whether this menu item only appears after a finish condition.
     *
     * @return {@code true} if it only appears after the case spin animation finish; {@code false} otherwise.
     */
    public boolean doesOnlyAppearAfterFinish() {
        return onlyAppearAfterFinish;
    }

    /**
     * Returns whether this menu item only appears if a page exists.
     *
     * @return {@code true} if it only appears when a page exists; {@code false} otherwise.
     */
    public boolean doesOnlyAppearIfPageExists() {
        return onlyAppearIfPageExists;
    }

    /**
     * Returns whether this menu item appears in direct case blocks.
     *
     * @return {@code true} if it appears in direct case blocks; {@code false} otherwise.
     */
    public boolean doesAppearInDirectCaseBlocks() {
        return appearInDirectCaseBlocks;
    }

    /**
     * Returns the {@link ItemStack} representing this menu item.
     *
     * @return The {@link ItemStack}.
     */
    public ItemStack getItemStack() {
        return itemBuilder.copy().build();
    }

    /**
     * Returns the {@link ItemStack} representing this menu item with dynamic placeholders for a player and case.
     *
     * @param playerData The {@link PlayerData} of the player.
     * @param crate The {@link CaseImpl} crate, may be null.
     * @param price The price of the case, may be null.
     * @return The {@link ItemStack} with placeholders replaced.
     */
    public ItemStack getItemStack(PlayerData playerData, CaseImpl crate, Integer price) {
        ItemBuilder builder = itemBuilder.copy();

        String playerGems = TextFormatUtil.getFormattedGems(playerData.getGems());
        String playerGemsCurrency = TextFormatUtil.getGemsUnit(playerData.getGems());

        String name = displayName.replace("{gems_amount}", playerGems).replace("{gems_currency}", playerGemsCurrency);
        List<String> loreLines = lore.stream().map(line -> line.replace("{gems_amount}", playerGems).replace("{gems_currency}", playerGemsCurrency)).toList();

        if (crate != null && price != null) {
            name = name.replace("{case_name}", crate.getDisplayName()).replace("{price_amount}", TextFormatUtil.getFormattedGems(price)).replace("{price_currency}", TextFormatUtil.getGemsUnit(price));
            loreLines = loreLines.stream().map(line -> line.replace("{case_name}", crate.getDisplayName()).replace("{price_amount}", TextFormatUtil.getFormattedGems(price)).replace("{price_currency}", TextFormatUtil.getGemsUnit(price))).toList();
        }

        builder.setDisplayName(MiniMessage.miniMessage().deserialize(name).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        builder.setLore(loreLines.stream()
                .map(line -> MiniMessage.miniMessage().deserialize(line).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .toList());

        return builder.build();
    }

    /**
     * Returns the {@link ItemStack} representing this menu item with dynamic placeholders for a player.
     *
     * @param playerData The {@link PlayerData} of the player.
     * @return The {@link ItemStack} with placeholders replaced.
     */
    public ItemStack getItemStack(PlayerData playerData) {
        return getItemStack(playerData, null, null);
    }

    /**
     * Builds the {@link ItemBuilder} for this menu item.
     *
     * @return The {@link ItemBuilder}.
     */
    private ItemBuilder buildItem() {
        String materialName = getString("material", "BARRIER").toUpperCase();
        Material material = Material.getMaterial(materialName);

        if (material == null) {
            Debug.warn("(MenuItem) There is no material with the name: " + materialName);
            return new ItemBuilder(Material.BARRIER, 1);
        }

        ItemBuilder builder = new ItemBuilder(material, getInt("amount", 1));

        if (getBoolean("glowing", false)) {
            builder.setGlowing();
        }

        builder.setDisplayName(MiniMessage.miniMessage().deserialize(displayName).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        builder.setLore(lore.stream().map(line -> MiniMessage.miniMessage().deserialize(line).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE)).toList());

        builder.setPlayerHeadData(getString("head-texture-value", "null"));

        if (action != null && !action.equalsIgnoreCase("null")) {
            builder.setSecret(action);
        }

        Integer customModelData = (Integer) map.get("custom-model-data");
        if (customModelData != null && customModelData != -1) {
            builder.setCustomModelData(customModelData);
        }

        return builder;
    }

    /**
     * Deserializes a string with MiniMessage if it contains {@code &} formatting codes.
     *
     * @param input The string to deserialize.
     * @return The deserialized string.
     */
    private String deserialize(String input) {
        return input.contains("&") ? MiniMessage.miniMessage().serialize(legacyComponentSerializer.deserialize(input)) : input;
    }

    /**
     * Gets a string value from the configuration map or returns a default.
     *
     * @param key The key to look for.
     * @param defaultValue The default value.
     * @return The string value or default.
     */
    private String getString(String key, String defaultValue) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : defaultValue;
    }

    /**
     * Gets an int value from the configuration map or returns a default.
     *
     * @param key The key to look for.
     * @param defaultValue The default value.
     * @return The int value or default.
     */
    private int getInt(String key, int defaultValue) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).intValue() : defaultValue;
    }

    /**
     * Gets a boolean value from the configuration map or returns a default.
     *
     * @param key The key to look for.
     * @param defaultValue The default value.
     * @return The boolean value or default.
     */
    private boolean getBoolean(String key, boolean defaultValue) {
        Object value = map.get(key);
        return value instanceof Boolean ? (Boolean) value : defaultValue;
    }

    /**
     * Gets the slots list from the configuration map.
     *
     * @return The list of slots, or an empty list if none exists.
     */
    @SuppressWarnings("unchecked")
    private List<Integer> getSlotsList() {
        Object value = map.get("slots");
        return value instanceof List<?> ? (List<Integer>) value : List.of();
    }

    /**
     * Gets the lore list from the configuration map.
     *
     * @return The lore list, or an empty list if none exists.
     */
    @SuppressWarnings("unchecked")
    private List<String> getLore() {
        Object value = map.get("lore");
        return value instanceof List<?> ? (List<String>) value : List.of();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public @NotNull Map<String, Object> serialize() {
        return map;
    }
}