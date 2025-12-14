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
package net.cubexa.caseopening.hooks;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Utility class for interacting with Vault's Economy system.
 * <p>
 * Provides methods to initialize the economy and deposit money into a player's account.
 * </p>
 */
public class VaultManager {

    private static Economy economy;

    /**
     * Initializes the Vault economy provider.
     *
     * @return {@code true} if an Economy provider was found and successfully initialized; {@code false} otherwise.
     */
    public static boolean init() {
        RegisteredServiceProvider<Economy> registeredServiceProvider = Bukkit.getServicesManager().getRegistration(Economy.class);

        if (registeredServiceProvider == null) {
            return false;
        }

        economy = registeredServiceProvider.getProvider();
        return true;
    }

    /**
     * Deposits a specified amount of money to the given player's account.
     *
     * @param offlinePlayer The player to deposit money to.
     * @param amount The amount of money to deposit.
     * @return The EconomyResponse from Vault if the economy is initialized, or {@code null} if no economy provider is available.
     */
    public static EconomyResponse addMoney(OfflinePlayer offlinePlayer, double amount) {
        if (economy != null) {
            return economy.depositPlayer(offlinePlayer, amount);
        }

        return null;
    }
}