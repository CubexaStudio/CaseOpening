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

import net.cubexa.caseopening.configs.objects.BedrockFormButton;
import net.cubexa.caseopening.debug.Debug;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.geysermc.cumulus.util.FormImage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds the values of the Bedrock Addon configuration and provides methods to load them.
 */
public class BedrockAddonConfigValues {

    public static boolean ENABLED;

    public static String MAIN_MENU_TITLE;
    public static List<BedrockFormButton> MAIN_MENU_BUTTONS;
    public static Map<String, CaseImage> MAIN_MENU_CASE_IMAGES;

    public static String CASE_PREVIEW_MENU_TITLE;
    public static List<BedrockFormButton> CASE_PREVIEW_MENU_BUTTONS;
    public static Map<String, CaseImage> CASE_PREVIEW_MENU_CASE_IMAGES;

    public static String CASE_BUY_MENU_TITLE;
    public static List<BedrockFormButton> CASE_BUY_MENU_BUTTONS;

    public static String CONFIRM_CASE_BUY_MENU_TITLE;
    public static String CONFIRM_CASE_BUY_MENU_CONTENT;
    public static String CONFIRM_CASE_BUY_MENU_CONFIRM_BUTTON_NAME;
    public static String CONFIRM_CASE_BUY_MENU_DECLINE_BUTTON_NAME;

    /**
     * Initializes the Bedrock Addon configuration values from a {@link YamlConfiguration}.
     *
     * @param bedrockAddonConfig The configuration file to load values from.
     */
    @SuppressWarnings("unchecked")
    public static void init(YamlConfiguration bedrockAddonConfig) {
        ENABLED = bedrockAddonConfig.getBoolean("enabled", false);

        MAIN_MENU_TITLE = bedrockAddonConfig.getString("main-menu.title", "CaseOpening");
        MAIN_MENU_BUTTONS = (List<BedrockFormButton>) bedrockAddonConfig.getList("main-menu.buttons");
        MAIN_MENU_CASE_IMAGES = loadCaseImages(bedrockAddonConfig.getConfigurationSection("main-menu.case-images"));

        CASE_PREVIEW_MENU_TITLE = bedrockAddonConfig.getString("case-preview-menu.title", "CaseOpening » View contents");
        CASE_PREVIEW_MENU_BUTTONS = (List<BedrockFormButton>) bedrockAddonConfig.getList("case-preview-menu.buttons");
        CASE_PREVIEW_MENU_CASE_IMAGES = loadCaseImages(bedrockAddonConfig.getConfigurationSection("case-preview-menu.case-images"));

        CASE_BUY_MENU_TITLE = bedrockAddonConfig.getString("case-buy-menu.title", "CaseOpening");
        CASE_BUY_MENU_BUTTONS = (List<BedrockFormButton>) bedrockAddonConfig.getList("case-buy-menu.buttons");

        CONFIRM_CASE_BUY_MENU_TITLE = bedrockAddonConfig.getString("confirm-case-buy-menu.title", "Buy {case_name}");
        CONFIRM_CASE_BUY_MENU_CONTENT = bedrockAddonConfig.getString("confirm-case-buy-menu.content", "Do you want to buy the {case_name} for {price_amount} {price_currency}?");
        CONFIRM_CASE_BUY_MENU_CONFIRM_BUTTON_NAME = bedrockAddonConfig.getString("confirm-case-buy-menu.confirm-button-name", "Yes");
        CONFIRM_CASE_BUY_MENU_DECLINE_BUTTON_NAME = bedrockAddonConfig.getString("confirm-case-buy-menu.decline-button-name", "No");
    }

    /**
     * Loads case images from a {@link ConfigurationSection}.
     *
     * @param section The configuration section containing case images.
     * @return A map of case IDs to {@link CaseImage} objects.
     */
    private static Map<String, CaseImage> loadCaseImages(ConfigurationSection section) {
        Map<String, CaseImage> images = new HashMap<>();
        if (section == null) return images;

        for (String caseId : section.getKeys(false)) {
            String typeName = section.getString(caseId + ".type");
            String value = section.getString(caseId + ".value");
            if (typeName == null || value == null) continue;
            try {
                FormImage.Type type = FormImage.Type.valueOf(typeName.replace("file", "path").toUpperCase());
                images.put(caseId, new CaseImage(type, value));
            } catch (IllegalArgumentException e) {
                Debug.warn("(Bedrock-Addon) '" + typeName.replace("file", "path") + "' is not a valid type of an image");
            }
        }
        return images;
    }

    /**
     * Represents a case image with a type and value.
     *
     * @param imageType The {@link FormImage.Type} of the image.
     * @param imageValue The value of the image.
     */
    public record CaseImage(FormImage.Type imageType, String imageValue) {}
}