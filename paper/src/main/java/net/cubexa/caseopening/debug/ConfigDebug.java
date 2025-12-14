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
package net.cubexa.caseopening.debug;

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.utils.messages.TextFormatUtil;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/**
 * Collects plugin configuration files and provides a method to upload them for debugging purposes.
 */
public class ConfigDebug {

    private String settingsConfigContent = "failed";
    private String messagesConfigContent = "";
    private String mainMenuConfigContent = "";
    private String caseBuyMenuConfigContent = "";
    private String caseSpinMenuConfigContent = "";
    private String casePreviewMenuConfigContent = "";
    private String bedrockAddonConfigContent = "";

    /**
     * Loads all relevant YAML configuration files from the plugin folder. <br>
     * Any read errors are logged to the {@link Debug} system.
     */
    public ConfigDebug() {
        try {
            settingsConfigContent = "=== settings.yml ===\n\n" + Files.readString(Path.of("./plugins/CaseOpening/configs/settings.yml")) + "\n\n";
            messagesConfigContent = "=== messages.yml ===\n\n" + Files.readString(Path.of("./plugins/CaseOpening/configs/messages.yml")) + "\n\n";
            mainMenuConfigContent = "=== main-menu.yml ===\n\n" + Files.readString(Path.of("./plugins/CaseOpening/configs/menus/main-menu.yml")) + "\n\n";
            caseBuyMenuConfigContent = "=== case-buy-menu.yml ===\n\n" + Files.readString(Path.of("./plugins/CaseOpening/configs/menus/case-buy-menu.yml")) + "\n\n";
            caseSpinMenuConfigContent = "=== case-spin-menu.yml ===\n\n" + Files.readString(Path.of("./plugins/CaseOpening/configs/menus/case-spin-menu.yml")) + "\n\n";
            casePreviewMenuConfigContent = "=== case-preview-menu.yml ===\n\n" + Files.readString(Path.of("./plugins/CaseOpening/configs/menus/case-preview-menu.yml")) + "\n\n";
            bedrockAddonConfigContent = "=== bedrock-addon.yml ===\n\n" + Files.readString(Path.of("./plugins/CaseOpening/configs/addons/bedrock-addon.yml"));
        } catch (IOException e) {
            Debug.error("(ConfigDebug) Failed to load the debug: " + e);
        }
    }

    /**
     * Uploads all loaded configuration files to a paste service asynchronously.
     *
     * @return A {@link CompletableFuture} containing the URL of the uploaded paste if successful, or {@code null} if failed.
     */
    public CompletableFuture<String> uploadDebug() {
        return CompletableFuture.supplyAsync(() -> {
            String pluginVersion = CaseOpeningPlugin.getInstance().getPluginVersion();
            HttpClient httpClient = HttpClient.newHttpClient();
            try {
                HttpRequest postRequest = HttpRequest.newBuilder()
                        .uri(URI.create("https://api.pastes.dev/post"))
                        .header("Content-Type", "text/yaml")
                        .header("User-Agent", "CaseOpening / " + pluginVersion + " - business@cubexa.net")
                        .POST(HttpRequest.BodyPublishers.ofString("Plugin Version: " + pluginVersion + "\n\n" + settingsConfigContent + messagesConfigContent + mainMenuConfigContent + caseBuyMenuConfigContent + caseSpinMenuConfigContent + casePreviewMenuConfigContent + bedrockAddonConfigContent))
                        .build();

                HttpResponse<String> postResponse = httpClient.send(postRequest, HttpResponse.BodyHandlers.ofString());
                return "https://pastes.dev/" + postResponse.body().split("\"")[3];
            } catch (IOException | InterruptedException e) {
                Debug.error("(ConfigDebug) Failed to read or send the debug: " + TextFormatUtil.stackTraceToString(e));
                return null;
            }
        }).exceptionally(ex -> {
            Debug.error("(ConfigDebug) Couldn't upload the debug: " + TextFormatUtil.stackTraceToString(ex));
            return null;
        });
    }
}