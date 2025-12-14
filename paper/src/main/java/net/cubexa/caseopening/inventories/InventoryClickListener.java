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
package net.cubexa.caseopening.inventories;

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.animations.CaseSpinAnimation;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.hooks.BedrockManager;
import net.cubexa.caseopening.manager.CasePurchaseManager;
import net.cubexa.caseopening.utils.PlayerInventoryUtil;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

/**
 * Listener class that handles all inventory click events for custom GUI menus
 * used in the CaseOpening plugin.
 * <p>
 * It intercepts clicks in inventories with a {@link CustomInventoryHolder} and
 * determines the appropriate action based on the menu ID and item secret.
 */
public class InventoryClickListener implements Listener {

    private final CaseOpeningPlugin plugin = CaseOpeningPlugin.getInstance();

    /**
     * Handles clicks in all plugin-related inventories.
     * <p>
     * Cancels the default click behavior and dispatches the click to the correct
     * menu handler (main menu, case buy menu, confirm buy menu, case preview, case spin).
     *
     * @param inventoryClickEvent The inventory click event.
     */
    @EventHandler
    public void onInventoryClick(InventoryClickEvent inventoryClickEvent) {
        Inventory clickedInventory = inventoryClickEvent.getClickedInventory();
        if (!(inventoryClickEvent.getWhoClicked() instanceof Player player) || clickedInventory == null || !(player.getOpenInventory().getTopInventory().getHolder() instanceof CustomInventoryHolder)) {
            return;
        }

        inventoryClickEvent.setCancelled(true);

        if (!(clickedInventory.getHolder() instanceof CustomInventoryHolder customInventoryHolder)) {
            return;
        }

        ItemStack clickedItem = inventoryClickEvent.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return;
        }

        ItemMeta itemMeta = clickedItem.getItemMeta();
        if (itemMeta == null) {
            return;
        }

        PersistentDataContainer data = itemMeta.getPersistentDataContainer();
        String secret = data.getOrDefault(plugin.getNamespacedKey(), PersistentDataType.STRING, "");

        String menuId = customInventoryHolder.getId();

        switch (secret.toLowerCase()) {
            case "main-menu" -> {
                if (!menuId.startsWith("case-spin-menu") || plugin.isBedrockAddonDisabled()) {
                    GUIManager.openMainMenu(player);
                    return;
                }

                BedrockManager.openBedrockFormIfPresent(player, "main-menu", null, false);
                return;
            }
            case "case-buy-menu" -> {
                GUIManager.openCaseBuyMenu(player);
                return;
            }
        }

        String[] menuIdArgs = splitSafe(menuId);
        Component prefix = MessagesUtil.getComponent("prefix");

        if (menuId.equalsIgnoreCase("main-menu")) {
            handleMainMenuClick(player, secret, inventoryClickEvent.getClick(), prefix);
        } else if (menuId.equalsIgnoreCase("case-buy-menu")) {
            CasePurchaseManager.handleCasesPurchase(player, clickedInventory, secret, prefix);
        } else if (menuId.startsWith("confirm-case-buy-menu")) {
            handleConfirmCaseBuyMenuClick(player, secret, menuIdArgs, prefix);
        } else if (menuId.startsWith("case-spin")) {
            handleCaseSpinMenuClick(player, secret, getArg(menuIdArgs, 1), prefix);
        } else if (menuId.startsWith("case-preview")) {
            handleCasePreviewMenuClick(player, secret, menuIdArgs, prefix);
        } else {
            Debug.warn("(InventoryClickListener) Plugin can't handle a menu with the id: " + menuId);
        }
    }

    /**
     * Processes clicks in the main menu. <br>
     * Opens a case on left-click or opens the case preview on right-click.
     *
     * @param player The {@link Player} who clicked.
     * @param secret The secret identifier stored in the clicked item.
     * @param clickType The {@link ClickType} (left/right).
     * @param prefix The message prefix {@link Component} for sending messages.
     */
    private void handleMainMenuClick(Player player, String secret, ClickType clickType, Component prefix) {
        String[] parts = splitSafe(secret);
        if (parts.length != 2 || !parts[0].equalsIgnoreCase("case")) {
            Debug.warn("(InventoryClickListener) (main-menu) Invalid secret: '" + secret + "'");
            return;
        }

        String caseId = getArg(parts, 1);
        if (clickType == ClickType.LEFT) {
            if (PlayerInventoryUtil.hasTooFewFreeSlots(player, SettingsConfigValues.CASE_OPENING_NEEDED_FREE_SLOTS)) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("open-case.not-enough-space", "{needed_free_slots}", String.valueOf(SettingsConfigValues.CASE_OPENING_NEEDED_FREE_SLOTS))));
                return;
            }

            tryOpenCase(player, caseId, false, prefix);
        } else if (clickType == ClickType.RIGHT) {
            plugin.getStorage().loadCase(caseId).thenAcceptAsync(crate -> {
                if (crate == null) {
                    Debug.warn("(InventoryClickListener) (main-menu) Tried to preview non-existing case: " + caseId);
                    return;
                }

                if (GUIManager.getMaxPage(crate) < 0) {
                    player.sendMessage(prefix.append(MessagesUtil.getComponent("case-preview.no-rewards")));
                    return;
                }

                GUIManager.openCasePreviewMenu(player, crate, 0, false);
            }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
        }
    }

    /**
     * Processes clicks in the confirm-case-buy menu. <br>
     * Handles direct purchase or declining the purchase.
     *
     * @param player The {@link Player} who clicked.
     * @param secret The secret identifier stored in the clicked item.
     * @param args Arguments extracted from the menu ID.
     * @param prefix The message prefix {@link Component} for sending messages.
     */
    private void handleConfirmCaseBuyMenuClick(Player player, String secret, String[] args, Component prefix) {
        if (secret.equalsIgnoreCase("confirm")) {
            CasePurchaseManager.handleDirectCasePurchase(player, getArg(args, 1), Integer.parseInt(getArg(args, 2)), Boolean.parseBoolean(getArg(args, 3)), prefix);
        } else if (secret.equalsIgnoreCase("decline")) {
            GUIManager.openMainMenu(player);
        } else {
            Debug.warn("(InventoryClickListener) (confirm-case-buy-menu) Unrecognized secret: '" + secret + "'");
        }
    }

    /**
     * Processes clicks in the case spin menu. <br>
     * Allows skipping animations or opening the case again.
     *
     * @param player The {@link Player} who clicked.
     * @param secret The secret identifier stored in the clicked item.
     * @param caseId The ID of the case associated with the menu.
     * @param prefix The message prefix {@link Component} for sending messages.
     */
    private void handleCaseSpinMenuClick(Player player, String secret, String caseId, Component prefix) {
        switch (secret.toLowerCase()) {
            case "skip-animation" -> {
                List<CaseSpinAnimation> animations = CaseSpinAnimation.caseSpinAnimations.get(player);
                if (animations == null || animations.isEmpty()) {
                    return;
                }
                CaseSpinAnimation last = animations.get(animations.size() - 1);
                if (last != null) last.skip();
            }

            case "open-again" -> tryOpenCase(player, caseId, true, prefix);

            default -> Debug.warn("(InventoryClickListener) (case-spin-menu) Unrecognized secret: '" + secret + "'");
        }
    }

    /**
     * Processes clicks in the case preview menu. <br>
     * Handles pagination and ensures valid pages.
     *
     * @param player The {@link Player} who clicked.
     * @param secret The secret identifier stored in the clicked item.
     * @param args Arguments extracted from the menu ID.
     * @param prefix The message prefix {@link Component} for sending messages.
     */
    private void handleCasePreviewMenuClick(Player player, String secret, String[] args, Component prefix) {
        String caseId = getArg(args, 1);
        int page = Integer.parseInt(getArg(args, 2));
        boolean menuOpenedFromCaseBlock = Boolean.parseBoolean(getArg(args, 3));

        plugin.getStorage().loadCase(caseId).thenAcceptAsync(crate -> {
            if (crate == null) {
                Debug.warn("(InventoryClickListener) (case-preview-menu) Tried to preview non-existing case: " + caseId);
                return;
            }

            switch (secret.toLowerCase()) {
                case "next-page" -> {
                    if (GUIManager.getMaxPage(crate) < page + 1) {
                        player.sendMessage(prefix.append(MessagesUtil.getComponent("case-preview.no-next-page")));
                        return;
                    }
                    GUIManager.openCasePreviewMenu(player, crate, page + 1, menuOpenedFromCaseBlock);
                }

                case "previous-page" -> {
                    if (page - 1 < 0) {
                        player.sendMessage(prefix.append(MessagesUtil.getComponent("case-preview.no-previous-page")));
                        return;
                    }
                    GUIManager.openCasePreviewMenu(player, crate, page - 1, menuOpenedFromCaseBlock);
                }

                default -> Debug.warn("(InventoryClickListener) (case-preview-menu) Unrecognized secret: '" + secret + "'");
            }
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Tries to open a case for the player. <br>
     * Checks if the player has enough cases, and optionally opens confirmation menus
     * or handles direct purchase if allowed.
     *
     * @param player The {@link Player} who wants to open the case.
     * @param caseId The ID of the case to open.
     * @param fromSpinMenu Whether this action is triggered from the case spin menu.
     * @param prefix The message prefix {@link Component} for sending messages.
     */
    private void tryOpenCase(Player player, String caseId, boolean fromSpinMenu, Component prefix) {
        plugin.getStorage().loadCase(caseId).thenAcceptAsync(crate -> {
            if (crate == null) {
                Debug.warn("(InventoryClickListener) (" + (fromSpinMenu ? "case-spin-menu" : "main-menu") + ") Tried to open non-existing case again: " + caseId);
                return;
            }

            plugin.getStorage().loadPlayerData(player.getUniqueId()).thenAcceptAsync(playerData -> {
                if (playerData.getCases(caseId) >= 1) {
                    crate.open(player, playerData, false);
                } else if (SettingsConfigValues.DIRECTLY_BUY_CASE_ENABLED) {
                    if (SettingsConfigValues.DIRECTLY_BUY_CASE_WITH_CONFIRM_MENU) {
                        if (plugin.isBedrockAddonDisabled()) {
                            GUIManager.openConfirmCaseBuyMenu(player, crate, fromSpinMenu);
                            return;
                        }

                        BedrockManager.openBedrockFormIfPresent(player, "confirm-case-buy-menu", crate, fromSpinMenu);
                    } else {
                        CasePurchaseManager.handleDirectCasePurchase(player, crate.getCaseId(), crate.getPrice(), fromSpinMenu, prefix);
                    }
                } else {
                    player.sendMessage(prefix.append(MessagesUtil.getComponent("open-case.no-cases")));
                }
            }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Safely splits a string by {@code :} and returns an empty array if the string is null.
     *
     * @param s The string to split.
     * @return An array of split substrings.
     */
    private String[] splitSafe(String s) {
        return s != null ? s.split(":") : new String[0];
    }

    /**
     * Safely retrieves an argument from a string array.
     *
     * @param array The array of strings.
     * @param index The index to retrieve.
     * @return The string at the index, or an empty string if out of bounds.
     */
    private String getArg(String[] array, int index) {
        return (index >= 0 && index < array.length) ? array[index] : "";
    }
}