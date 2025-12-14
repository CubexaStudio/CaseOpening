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
package net.cubexa.caseopening.manager;

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.configs.objects.MenuItem;
import net.cubexa.caseopening.configs.values.MenuConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.hooks.BedrockManager;
import net.cubexa.caseopening.inventories.GUIManager;
import net.cubexa.caseopening.utils.ValueChecker;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the purchase of cases by players. <br>
 * Handles both purchases via menu interactions and direct case purchases. <br>
 * Prevents concurrent purchases for the same player.
 */
public class CasePurchaseManager {

    private static final CaseOpeningPlugin plugin = CaseOpeningPlugin.getInstance();
    private static final Set<UUID> casePurchaseInProgress = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /**
     * Handles the purchase of cases triggered from a menu. <br>
     * Verifies the secret, the case ID, and player's gems. <br>
     * Updates the player's inventory and storage asynchronously.
     *
     * @param player The {@link Player} attempting to buy cases.
     * @param inventory The menu {@link Inventory} to update after purchase.
     * @param secret The secret string representing the case purchase command.
     * @param prefix The message prefix {@link Component} to use for sending feedback to the player.
     */
    public static void handleCasesPurchase(Player player, Inventory inventory, String secret, Component prefix) {
        UUID uuid = player.getUniqueId();
        if (!casePurchaseInProgress.add(uuid)) return;

        String[] parts = splitSafe(secret);
        if (parts.length != 4 || !parts[0].equalsIgnoreCase("buy-case")) {
            failCasePurchase(uuid, "(CasePurchaseManager) (case-buy-menu) Unrecognized secret: '" + secret + "'");
            return;
        }

        if (!ValueChecker.isValidInt(parts[2], true) || !ValueChecker.isValidInt(parts[3], false)) {
            failCasePurchase(uuid, "(CasePurchaseManager) (case-buy-menu) Invalid amount or price: '" + secret + "'");
            return;
        }

        String caseId = parts[1];
        int amount = Integer.parseInt(parts[2]);
        int price = Integer.parseInt(parts[3]);

        plugin.getStorage().loadCase(caseId).thenAccept(crate -> {
            if (crate == null) {
                failCasePurchase(uuid, "(CasePurchaseManager) (case-buy-menu) Tried to buy non-existing case: " + caseId);
                return;
            }

            plugin.getStorage().loadPlayerData(uuid).thenAccept(playerData -> {
                if (playerData.getGems() < price) {
                    casePurchaseInProgress.remove(uuid);
                    player.sendMessage(prefix.append(MessagesUtil.getComponent("buy-cases.not-enough-gems")));
                    return;
                }

                playerData.removeGems(price);
                playerData.addCases(caseId, amount);

                plugin.getStorage().savePlayerData(playerData).thenAcceptAsync(unused -> {
                    casePurchaseInProgress.remove(uuid);

                    player.sendMessage(prefix.append(MessagesUtil.getComponent("buy-cases.success", "{case_name}", crate.getDisplayName(), "{amount}", String.valueOf(amount))));

                    if (inventory != null) {
                        for (MenuItem menuItem : MenuConfigValues.CASE_BUY_MENU_ITEMS) {
                            ItemStack itemStack = menuItem.getItemStack(playerData);
                            for (int slot : menuItem.getSlots()) {
                                inventory.setItem(slot, itemStack);
                            }
                        }
                    }
                }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
            });
        });
    }

    /**
     * Handles a direct purchase of a single case. <br>
     * Deducts the price from the player's gems, optionally opens the case immediately,
     * and updates the player's data asynchronously.
     *
     * @param player The {@link Player} attempting to buy the case.
     * @param caseId The ID of the case to purchase.
     * @param price The price in gems.
     * @param openDirectly Whether to open the case immediately after purchase.
     * @param prefix The message prefix {@link Component} to use for sending feedback to the player.
     */
    public static void handleDirectCasePurchase(Player player, String caseId, int price, boolean openDirectly, Component prefix) {
        UUID uuid = player.getUniqueId();
        if (!casePurchaseInProgress.add(uuid)) return;

        plugin.getStorage().loadCase(caseId).thenAccept(crate -> {
            if (crate == null) {
                failCasePurchase(uuid, "(CasePurchaseManager) (direct-buy) Tried to buy non-existing case: " + caseId);
                return;
            }

            plugin.getStorage().loadPlayerData(uuid).thenAccept(playerData -> {
                if (playerData.getGems() < price) {
                    casePurchaseInProgress.remove(uuid);
                    player.sendMessage(prefix.append(MessagesUtil.getComponent("buy-cases.not-enough-gems")));
                    return;
                }

                playerData.removeGems(price);
                if (!openDirectly) {
                    playerData.addCases(caseId, 1);
                }

                plugin.getStorage().savePlayerData(playerData).thenAcceptAsync(unused -> {
                    casePurchaseInProgress.remove(uuid);

                    player.sendMessage(prefix.append(MessagesUtil.getComponent("buy-cases.success", "{case_name}", crate.getDisplayName(), "{amount}", "1")));

                    if (openDirectly) {
                        crate.open(player, playerData, true);
                        return;
                    }

                    if (plugin.isBedrockAddonDisabled()) {
                        GUIManager.openMainMenu(player);
                        return;
                    }

                    BedrockManager.openBedrockFormIfPresent(player, "main-menu", null, false);
                }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
            });
        });
    }

    /**
     * Marks a case purchase as failed and removes the player from the in-progress set. <br>
     * Logs a warning message using the Debug.
     *
     * @param uuid The UUID of the player whose purchase failed.
     * @param message The debug message to log.
     */
    private static void failCasePurchase(UUID uuid, String message) {
        casePurchaseInProgress.remove(uuid);
        Debug.warn(message);
    }

    /**
     * Splits a string safely by {@code :}. <br>
     * Returns an empty array if the input is {@code null}.
     *
     * @param s The string to split.
     * @return The split parts as an array of {@link String}.
     */
    private static String[] splitSafe(String s) {
        return s != null ? s.split(":") : new String[0];
    }
}