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
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.debug.details.SoftwareDetails;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Central debug utility for the CaseOpening plugin.
 * <p>
 * Allows logging of messages at different levels (INFO, WARN, ERROR), storing them
 * internally and optionally uploading them to an external service for inspection.
 * <p>
 * Supports a configurable debug level, timestamped messages, and asynchronous
 * debug uploads.
 */
public class Debug {

    private final DateTimeFormatter dateTimeFormat;
    private final StringBuilder debugMessages;
    private final int debugLevel;

    /**
     * Creates a new {@link Debug} instance with a specific debug level.
     *
     * @param debugLevel The level of debugging detail.
     */
    public Debug(int debugLevel) {
        this.dateTimeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");
        this.debugMessages = new StringBuilder().append("\n[").append(LocalDateTime.now().format(dateTimeFormat)).append("] [INFO] The Debug service has been started");
        this.debugLevel = debugLevel;
    }

    /**
     * Adds a timestamped debug message to the internal log.
     *
     * @param debugMessage The message to append.
     */
    public void addDebugMessage(String debugMessage) {
        debugMessages.append("\n").append("[").append(LocalDateTime.now().format(dateTimeFormat)).append("] ").append(debugMessage);
    }

    /**
     * Asynchronously uploads the accumulated debug messages to the external
     * paste service and returns the resulting URL.
     *
     * @return A {@link CompletableFuture} containing the URL of the uploaded debug log.
     * @throws CompletionException if the upload fails.
     */
    public CompletableFuture<String> uploadDebug() {
        return CompletableFuture.supplyAsync(() -> {
            String pluginVersion = CaseOpeningPlugin.getInstance().getPluginVersion();
            SoftwareDetails softwareDetails = new SoftwareDetails(debugLevel);

            HttpClient httpClient = HttpClient.newHttpClient();
            try {
                HttpRequest postRequest = HttpRequest.newBuilder()
                        .uri(new URI("https://api.pastes.dev/post"))
                        .header("Content-Type", "text/log")
                        .header("User-Agent", "CaseOpening / " + pluginVersion + " - business@cubexa.net")
                        .POST(HttpRequest.BodyPublishers.ofString("Plugin Version: " + pluginVersion + softwareDetails.getFormattedDetails() + debugMessages.toString() + "\n\nConfigs » " + (SettingsConfigValues.DEBUG_WITH_CONFIGS ? new ConfigDebug().uploadDebug().join() : "Not provided")))
                        .build();

                HttpResponse<String> postResponse = httpClient.send(postRequest, HttpResponse.BodyHandlers.ofString());
                return "https://pastes.dev/" + postResponse.body().split("\"")[3];
            } catch (URISyntaxException | IOException | InterruptedException e) {
                throw new RuntimeException("Failed to upload the debug: ", e);
            }
        }).exceptionally(ex -> {
            CaseOpeningPlugin.getInstance().getLogger().severe("Couldn't upload the debug: " + ex);
            throw new CompletionException(ex);
        });
    }

    /**
     * Adds an INFO-level message to the debug log.
     *
     * @param message The message to log.
     */
    public static void info(String message) {
        Debug debug = CaseOpeningPlugin.getInstance().getDebug();
        if (debug != null) {
            debug.addDebugMessage("[INFO] " + message);
        }
    }

    /**
     * Adds a WARN-level message to the debug log.
     *
     * @param message The message to log.
     */
    public static void warn(String message) {
        Debug debug = CaseOpeningPlugin.getInstance().getDebug();
        if (debug != null) {
            debug.addDebugMessage("[WARN] " + message);
        }
    }

    /**
     * Adds an ERROR-level message to the debug log.
     *
     * @param message The message to log.
     */
    public static void error(String message) {
        Debug debug = CaseOpeningPlugin.getInstance().getDebug();
        if (debug != null) {
            debug.addDebugMessage("[ERROR] " + message);
        }
    }
}