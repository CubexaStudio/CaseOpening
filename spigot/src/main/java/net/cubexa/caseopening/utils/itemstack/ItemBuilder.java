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
package net.cubexa.caseopening.utils.itemstack;

import net.cubexa.caseopening.CaseOpeningPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

/**
 * Utility class for building and modifying {@link ItemStack} instances in a fluent and convenient way.
 * <p>
 * Supports setting display names, lore, custom model data, glowing effect, player head textures, and custom persistent data.
 * Also provides a method to copy an existing item stack and a static helper to get colored glass panes by ID.
 */
public class ItemBuilder {

    public final ItemStack itemStack;
    private final ItemMeta itemMeta;

    /**
     * Creates a new {@link ItemBuilder} with the given material and amount.
     *
     * @param material The {@link Material} of the item.
     * @param amount The amount of items in the stack.
     */
    public ItemBuilder(Material material, int amount) {
        this.itemStack = new ItemStack(material, amount);
        this.itemMeta = itemStack.getItemMeta();
    }

    /**
     * Creates a new {@link ItemBuilder} from an existing {@link ItemStack}.
     *
     * @param itemStack The item stack to wrap.
     */
    public ItemBuilder(ItemStack itemStack) {
        this.itemStack = itemStack;
        this.itemMeta = itemStack.getItemMeta();
    }

    /**
     * Sets the display name of the item.
     *
     * @param displayName The string representing the display name. Supports §-color codes.
     * @return The {@link ItemBuilder} instance, for fluent chaining.
     */
    public ItemBuilder setDisplayName(String displayName) {
        itemMeta.setDisplayName(displayName);
        return this;
    }

    /**
     * Sets the lore of the item.
     *
     * @param lore A list of strings representing the item's lore. Supports §-color codes.
     * @return The {@link ItemBuilder} instance, for fluent chaining.
     */
    public ItemBuilder setLore(List<String> lore) {
        itemMeta.setLore(lore);
        return this;
    }

    /**
     * Adds a glowing effect to the item without applying an actual enchantment visible to the player.
     *
     * @return The {@link ItemBuilder} instance, for fluent chaining.
     */
    public ItemBuilder setGlowing() {
        itemMeta.addEnchant(Enchantment.MENDING, 1, true);
        itemMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        return this;
    }

    /**
     * Sets a custom texture for a player head item.
     * <p>
     * Only applies if the item type is {@link Material}{@code #PLAYER_HEAD}.
     *
     * @param textureValue The base64 texture value to apply.
     * @return The {@link ItemBuilder} instance, for fluent chaining.
     */
    public ItemBuilder setPlayerHeadData(String textureValue) {
        if (itemStack.getType() == Material.PLAYER_HEAD && textureValue != null && !textureValue.equalsIgnoreCase("null") && !textureValue.isBlank()) {
            SkullMeta skullMeta = (SkullMeta) itemMeta;
            try {
                UUID id = UUID.randomUUID();

                Object gameProfile = Class.forName("com.mojang.authlib.GameProfile")
                        .getConstructor(UUID.class, String.class)
                        .newInstance(id, null);

                Object property = Class.forName("com.mojang.authlib.properties.Property")
                        .getConstructor(String.class, String.class)
                        .newInstance("textures", textureValue);

                Method getProperties = gameProfile.getClass().getMethod("getProperties");
                Object props = getProperties.invoke(gameProfile);
                Method put = props.getClass().getMethod("put", Object.class, Object.class);
                put.invoke(props, "textures", property);

                Field profileField = skullMeta.getClass().getDeclaredField("profile");
                profileField.setAccessible(true);
                profileField.set(skullMeta, gameProfile);

                itemStack.setItemMeta(skullMeta);
            } catch (Exception e) {
                Bukkit.getLogger().warning("Failed to apply custom head texture: " + e.getMessage());
            }
        }
        return this;
    }

    /**
     * Sets the custom model data for the item.
     *
     * @param data The custom model data integer.
     * @return The {@link ItemBuilder} instance, for fluent chaining.
     */
    public ItemBuilder setCustomModelData(int data) {
        itemMeta.setCustomModelData(data);
        return this;
    }

    /**
     * Sets a secret string into the item's persistent data container.
     * But if the string is {@code null} or blank, no secret will be set.
     *
     * @param secret The secret value to store.
     * @return The {@link ItemBuilder} instance, for fluent chaining.
     */
    public ItemBuilder setSecret(String secret) {
        if (secret == null || secret.equalsIgnoreCase("null") || secret.isBlank()) {
            return this;
        }

        itemMeta.getPersistentDataContainer().set(CaseOpeningPlugin.getInstance().getNamespacedKey(), PersistentDataType.STRING, secret);

        return this;
    }

    /**
     * Creates a copy of this {@link ItemBuilder} and its item stack.
     * <p>
     * Copies all relevant meta data including display name, lore, persistent data, enchantments, and custom model data.
     *
     * @return A new {@link ItemBuilder} instance with the same item and metadata.
     */
    public ItemBuilder copy() {
        return new ItemBuilder(build().clone());
    }

    /**
     * Builds and returns the final {@link ItemStack} instance with all applied modifications.
     *
     * @return The resulting {@link ItemStack}.
     */
    public ItemStack build() {
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    /**
     * Returns a colored glass pane {@link ItemStack} by its numeric ID.
     * <p>
     * IDs 0–15 correspond to specific colors, anything else defaults to plain glass.
     *
     * @param id The numeric ID representing a color.
     * @return A {@link ItemStack} of the specified colored glass pane.
     */
    public static ItemStack getGlassById(int id) {
        return switch (id) {
            case 0 -> new ItemBuilder(Material.WHITE_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 1 -> new ItemBuilder(Material.ORANGE_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 2 -> new ItemBuilder(Material.MAGENTA_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 3 -> new ItemBuilder(Material.LIGHT_BLUE_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 4 -> new ItemBuilder(Material.YELLOW_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 5 -> new ItemBuilder(Material.LIME_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 6 -> new ItemBuilder(Material.PINK_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 7 -> new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 8 -> new ItemBuilder(Material.LIGHT_GRAY_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 9 -> new ItemBuilder(Material.CYAN_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 10 -> new ItemBuilder(Material.PURPLE_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 11 -> new ItemBuilder(Material.BLUE_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 12 -> new ItemBuilder(Material.BROWN_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 13 -> new ItemBuilder(Material.GREEN_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 14 -> new ItemBuilder(Material.RED_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            case 15 -> new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE, 1).setDisplayName(" ").build();
            default -> new ItemBuilder(Material.GLASS_PANE, 1).setDisplayName(" ").build();
        };
    }
}