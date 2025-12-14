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

import org.bukkit.inventory.ItemStack;

import java.util.Base64;

/**
 * Utility class for serializing and deserializing {@link ItemStack} objects to and from Base64 strings.
 * <p>
 * Useful for storing ItemStacks in databases or configuration files in a compact string format.
 */
public class Base64ItemStackConverter {

    /**
     * Encodes the given {@link ItemStack} into a Base64 string.
     *
     * @param itemStack The item stack to serialize. If {@code null}, an empty string is returned.
     * @return A Base64 string representing the encoded {@link ItemStack}.
     */
    public static String encode(ItemStack itemStack) {
        if (itemStack == null) {
            return "";
        }

        return Base64.getEncoder().encodeToString(itemStack.serializeAsBytes());
    }

    /**
     * Decodes a Base64-encoded string back into an {@link ItemStack}.
     *
     * @param base64 The Base64 string to decode. If {@code null} or empty, {@code null} is returned.
     * @return The decoded {@link ItemStack}, or {@code null} if the input was invalid.
     */
    public static ItemStack decode(String base64) {
        if (base64 == null || base64.isEmpty()) {
            return null;
        }

        return ItemStack.deserializeBytes(Base64.getDecoder().decode(base64));
    }
}