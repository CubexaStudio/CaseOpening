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
package net.cubexa.caseopening.utils.messages;

import net.cubexa.caseopening.debug.Debug;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.HashMap;
import java.util.Map;

/**
 * Provides utility methods for loading, retrieving, and formatting messages from configuration files.
 */
public class MessagesUtil {

    private static final Map<String, String> messages = new HashMap<>();

    /**
     * Initializes the messages map from a {@link YamlConfiguration}.
     * Automatically converts color codes starting with {@code &} to Spigot format ({@code §}).
     *
     * @param messagesConfig The {@link YamlConfiguration} containing all messages.
     */
    public static void init(YamlConfiguration messagesConfig) {
        for (String key : messagesConfig.getKeys(true)) {
            String rawMessage = messagesConfig.getString(key);

            if (rawMessage == null) {
                continue;
            }

            messages.put(key, translateAlternateColorCodesIfNeeded(rawMessage));
        }
    }

    /**
     * Retrieves a formatted message for a given key and replaces any provided placeholders.
     * Placeholders should be provided as key-value pairs, for example: {@code "{player}", "Steve"}.
     *
     * @param key The key of the message to retrieve.
     * @param placeholders Optional placeholders to replace in the message. Must be in pairs.
     * @return The formatted message string, or an empty string if the key does not exist.
     * @throws IllegalArgumentException If the number of provided placeholders is not even.
     */
    public static String getMessage(String key, String... placeholders) {
        String message = messages.get(key);
        if (message == null) {
            Debug.warn("(MessagesUtil) There is no message with the key: " + key);
            return "";
        }

        if (placeholders.length % 2 != 0) {
            throw new IllegalArgumentException("(MessagesUtil) The number of given placeholders is not even (" + placeholders.length + ")");
        }

        for (int i = 0; i < placeholders.length; i += 2) {
            String placeholder = placeholders[i];
            String value = placeholders[i + 1];
            message = message.replace(placeholder, value);
        }

        return message;
    }

    /**
     * Retrieves the raw string message for a given key without any formatting or placeholder replacement.
     *
     * @param key The key of the message to retrieve.
     * @return The raw message string, or an empty string if the key does not exist.
     */
    public static String getRaw(String key) {
        return messages.getOrDefault(key, "");
    }

    /**
     * Translates color codes in the given input string only if it contains the
     * alternative color character {@code &}. If no such character is present, the input
     * is returned unchanged.
     *
     * @param input The input string that may contain color codes.
     * @return The translated string if color codes were found, otherwise the original string.
     */
    public static String translateAlternateColorCodesIfNeeded(String input) {
        return input.contains("&") ? ChatColor.translateAlternateColorCodes('&', input) : input;
    }
}