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

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Represents a button in a bedrock with optional image support.
 */
@SerializableAs("bedrockbutton")
public class BedrockFormButton implements ConfigurationSerializable {

    private final int priority;
    private final String name;
    private final String action;
    private final boolean withImage;
    private String imageTypeName;
    private String imageValue;
    private final String casePermission;

    /**
     * Constructs a {@link BedrockFormButton} from a serialized map of properties.
     *
     * @param result The map containing serialized values for this button.
     */
    public BedrockFormButton(Map<String, Object> result) {
        this.priority = (int) result.getOrDefault("priority", 0);
        this.name = (String) result.getOrDefault("name", "null");
        this.action = (String) result.getOrDefault("action", "null");
        this.withImage = (boolean) result.getOrDefault("image.enabled", false);
        if (withImage) {
            this.imageTypeName = (String) result.getOrDefault("image.type", "FILE");
            this.imageValue = (String) result.getOrDefault("image.value", "chest.png");
        }
        this.casePermission = (String) result.getOrDefault("required-permission", null);
    }

    /**
     * Returns the priority of this button. Higher values indicate higher priority.
     *
     * @return The priority.
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Returns the display name of this button.
     *
     * @return The name as a string.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the action string associated with this button.
     *
     * @return The action as a string.
     */
    public String getAction() {
        return action;
    }

    /**
     * Returns whether this button is without an image.
     *
     * @return {@code true} if this button has no image; {@code false} otherwise.
     */
    public boolean isWithoutImage() {
        return !withImage;
    }

    /**
     * Returns the type of the image associated with this button.
     *
     * @return The image type name as a string.
     */
    public String getImageTypeName() {
        return imageTypeName;
    }

    /**
     * Returns the value of the image associated with this button.
     *
     * @return The image value as a string.
     */
    public String getImageValue() {
        return imageValue;
    }

    /**
     * Checks if the given player has the required permission for this button.
     *
     * @param player The {@link Player} to check permissions for.
     * @return {@code true} if no permission is required or the player has the permission; {@code false} otherwise.
     */
    public boolean hasRequiredPermission(Player player) {
        return casePermission == null || player.hasPermission(casePermission);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public @NotNull Map<String, Object> serialize() {
        return Map.of();
    }
}