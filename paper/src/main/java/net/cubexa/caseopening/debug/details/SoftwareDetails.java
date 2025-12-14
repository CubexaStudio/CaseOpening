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
package net.cubexa.caseopening.debug.details;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;

import java.lang.management.ManagementFactory;
import java.util.stream.Collectors;

/**
 * Collects software and server details for debugging purposes.
 */
public class SoftwareDetails {

    private final String serverMode;
    private String startCommand = "debug level too low";
    private String osName = "debug level too low";
    private String osVersion = "debug level too low";
    private String osArchitecture = "debug level too low";
    private String javaVersion = "debug level too low";
    private String javaVendor = "debug level too low";
    private String javaRuntime = "debug level too low";
    private String serverSoftware = "debug level too low";
    private String serverVersion = "debug level too low";
    private String serverWorlds = "debug level too low";
    private String loadedPluginsAmount = "debug level too low";
    private String loadedPlugins = "debug level too low";

    /**
     * Constructs a SoftwareDetails object, gathering info depending on the debug level.
     *
     * @param debugLevel The level of details to gather.
     */
    public SoftwareDetails(int debugLevel) {
        serverMode = Bukkit.getOnlineMode() ? "Online" : "Offline";

        if (debugLevel >= 1) {
            this.serverSoftware = Bukkit.getName();
            this.serverVersion = Bukkit.getBukkitVersion() + " / " + Bukkit.getVersion();
            this.serverWorlds = Bukkit.getWorlds().stream().map(World::getName).collect(Collectors.joining(" + "));
        }

        if (debugLevel >= 2) {
            this.javaVersion = System.getProperty("java.version");
            this.javaVendor = System.getProperty("java.vendor");
            this.javaRuntime = System.getProperty("java.runtime.name") + " " + System.getProperty("java.runtime.version");
        }

        if (debugLevel >= 3) {
            this.startCommand = String.valueOf(ManagementFactory.getRuntimeMXBean().getInputArguments());
            this.osName = System.getProperty("os.name");
            this.osVersion = System.getProperty("os.version");
            this.osArchitecture = System.getProperty("os.arch");
        }

        if (debugLevel >= 4) {
            initPlugins();
        }
    }

    /**
     * Returns a formatted string with all collected software and server details.
     *
     * @return The formatted debug information.
     */
    public String getFormattedDetails() {
        return "\n\n=== Software Details ===\n" +
                "\nServer Mode: " + serverMode +
                "\nServer Software: " + serverSoftware +
                "\nServer Version: " + serverVersion +
                "\nServer Worlds: " + serverWorlds +
                "\nJava Version: " + javaVersion +
                "\nJava Vendor: " + javaVendor +
                "\nJava Runtime: " + javaRuntime +
                "\nOS-Name: " + osName +
                "\nOS-Version: " + osVersion +
                "\nOS-Architecture: " + osArchitecture +
                "\nStart Command: " + startCommand +
                "\nLoaded Plugins (amount): " + loadedPluginsAmount +
                "\nLoaded Plugins: " + loadedPlugins + "\n";
    }

    /**
     * Gathers all loaded plugins and their versions.
     */
    private void initPlugins() {
        Plugin[] plugins = Bukkit.getPluginManager().getPlugins();
        this.loadedPluginsAmount = String.valueOf(plugins.length);

        StringBuilder pluginNamesBuilder = new StringBuilder();
        for (Plugin plugin : plugins) {
            pluginNamesBuilder.append(plugin.getName()).append(" (").append(plugin.getDescription().getVersion()).append("), ");
        }

        if (pluginNamesBuilder.length() > 2) {
            pluginNamesBuilder.setLength(pluginNamesBuilder.length() - 2);
        }

        this.loadedPlugins = pluginNamesBuilder.toString();
    }
}