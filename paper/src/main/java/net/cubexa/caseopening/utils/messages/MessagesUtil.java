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

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.debug.Debug;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.HashMap;
import java.util.Map;

/**
 * Provides utility methods for loading, retrieving, and formatting messages from configuration files.
 */
public class MessagesUtil {

    private static final Map<String, String> messages = new HashMap<>();

    /**
     * Initializes the messages map from a {@link YamlConfiguration}. <br>
     * Automatically converts legacy color codes if present.
     *
     * @param messagesConfig The {@link YamlConfiguration} containing all messages.
     */
    public static void init(YamlConfiguration messagesConfig) {
        LegacyComponentSerializer legacyComponentSerializer = CaseOpeningPlugin.getInstance().getLegacyComponentSerializer();
        for (String key : messagesConfig.getKeys(true)) {
            String rawMessage = messagesConfig.getString(key);

            if (rawMessage == null) {
                continue;
            }

            messages.put(key, rawMessage.contains("&") ? MiniMessage.miniMessage().serialize(legacyComponentSerializer.deserialize(rawMessage)) : rawMessage);
        }
    }

    /**
     * Retrieves a {@link Component} for a given message key and replaces any provided placeholders.
     * Placeholders should be provided as key-value pairs, for Example: {@code "{player}", "Steve"}.
     *
     * @param key The key of the message to retrieve.
     * @param placeholders Optional placeholders to replace in the message. Must be in pairs.
     * @return The {@link Component} representing the formatted message, or an empty component if the key does not exist.
     * @throws IllegalArgumentException If the number of provided placeholders is not even.
     */
    public static Component getComponent(String key, String... placeholders) {
        String message = messages.get(key);
        if (message == null) {
            Debug.warn("(MessagesUtil) There is no message with the key: " + key);
            return Component.empty();
        }

        if (placeholders.length % 2 != 0) {
            throw new IllegalArgumentException("(MessagesUtil) The number of given placeholders is not even (" + placeholders.length + ")");
        }

        for (int i = 0; i < placeholders.length; i += 2) {
            String placeholder = placeholders[i];
            String value = placeholders[i + 1];
            message = message.replace(placeholder, value);
        }

        return MiniMessage.miniMessage().deserialize(message);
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
}