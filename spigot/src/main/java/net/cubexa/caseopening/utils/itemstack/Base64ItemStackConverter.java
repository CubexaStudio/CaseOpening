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
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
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

        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(); BukkitObjectOutputStream bukkitObjectOutputStream = new BukkitObjectOutputStream(byteArrayOutputStream)) {
            bukkitObjectOutputStream.writeObject(itemStack);

            return Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("(Base64ItemConverter) Failed to encode an ItemStack", e);
        }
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

        try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(Base64.getDecoder().decode(base64)); BukkitObjectInputStream bukkitObjectInputStream = new BukkitObjectInputStream(byteArrayInputStream)) {
            return (ItemStack) bukkitObjectInputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("(Base64ItemConverter) Failed to decode an Base64 representation of an ItemStack", e);
        }
    }
}