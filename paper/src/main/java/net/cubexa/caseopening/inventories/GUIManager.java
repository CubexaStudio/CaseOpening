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
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.cases.rewards.CaseRewardImpl;
import net.cubexa.caseopening.configs.objects.MenuItem;
import net.cubexa.caseopening.configs.values.MenuConfigValues;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.players.PlayerData;
import net.cubexa.caseopening.utils.ValueHolders;
import net.cubexa.caseopening.utils.itemstack.ItemBuilder;
import net.cubexa.caseopening.utils.messages.TextFormatUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/**
 * Utility class for managing and opening all custom GUI menus for the CaseOpening plugin.
 * <p>
 * Provides methods for opening the main menu, case buy menu, confirmation menus, and case preview menus.
 * Handles player-specific data and permissions when displaying items.
 * </p>
 */
public class GUIManager {
    
    private static final CaseOpeningPlugin plugin = CaseOpeningPlugin.getInstance();

    /**
     * Opens the main menu inventory for the specified player. <br>
     * Loads player data and available cases asynchronously and populates the menu.
     *
     * @param player The player to open the main menu for.
     */
    public static void openMainMenu(Player player) {
        Inventory inventory = Bukkit.createInventory(new CustomInventoryHolder("main-menu"), MenuConfigValues.MAIN_MENU_SIZE, MiniMessage.miniMessage().deserialize(MenuConfigValues.MAIN_MENU_TITLE));

        CompletableFuture<PlayerData> playerDataFuture = plugin.getStorage().loadPlayerData(player.getUniqueId());
        CompletableFuture<List<CaseImpl>> loadedCasesFuture = plugin.getStorage().loadAllCases();

        playerDataFuture.thenCombineAsync(loadedCasesFuture, (playerData, loadedCases) -> new ValueHolders.Pair<>(playerData, loadedCases.stream().filter(crate -> crate.getPermission() == null || player.hasPermission(crate.getPermission())).toList())).thenAcceptAsync(valuePair -> {
            if (MenuConfigValues.MAIN_MENU_GLASS_ENABLED) {
                for (int i = (inventory.getSize() - 9); i < inventory.getSize(); i++) {
                    inventory.setItem(i, ItemBuilder.getGlassById(MenuConfigValues.MAIN_MENU_GLASS_ID));
                }
            }

            PlayerData playerData = valuePair.first();
            for (MenuItem menuItem : MenuConfigValues.MAIN_MENU_ITEMS) {
                if (menuItem.hasRequiredPermission(player)) {
                    ItemStack itemStack = menuItem.getItemStack(playerData);
                    for (int slot : menuItem.getSlots()) {
                        inventory.setItem(slot, itemStack);
                    }
                }
            }

            List<CaseImpl> cases = valuePair.second();
            if (MenuConfigValues.MAIN_MENU_CASE_SLOTS.size() < cases.size()) {
                Debug.warn("(GUIManager) There are not enough specified case slots for the amount of crates (main-menu.yml)");
                return;
            }

            int index = 0;
            for (CaseImpl crate : cases) {
                Integer indexSlot = MenuConfigValues.MAIN_MENU_CASE_SLOTS.get(index);
                int casesAmount = playerData.getCases(crate.getCaseId());

                ItemBuilder caseItemBuilder = new ItemBuilder(crate.getItemStack());

                caseItemBuilder.setDisplayName(MiniMessage.miniMessage().deserialize(crate.getDisplayName()).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE));

                caseItemBuilder.setLore(MenuConfigValues.MAIN_MENU_CASE_ICON_ITEMS_LORE.stream()
                        .map(line -> line
                                .replace("{cases_amount}", String.valueOf(casesAmount))
                                .replace("{cases_unit}", TextFormatUtil.getCasesUnit(casesAmount))
                                .replace("{case_name}", crate.getDisplayName()))
                        .map(GUIManager::deserializeLoreLine)
                        .toList());

                caseItemBuilder.setSecret("case:" + crate.getCaseId());

                if (crate.isWithGlowing()) {
                    caseItemBuilder.setGlowing();
                }

                inventory.setItem(indexSlot, caseItemBuilder.build());
                index++;
            }

            player.openInventory(inventory);
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Opens the case buy menu inventory for the specified player.
     *
     * @param player The player to open the case buy menu for.
     */
    public static void openCaseBuyMenu(Player player) {
        Inventory inventory = Bukkit.createInventory(new CustomInventoryHolder("case-buy-menu"), MenuConfigValues.CASE_BUY_MENU_SIZE, MiniMessage.miniMessage().deserialize(MenuConfigValues.CASE_BUY_MENU_TITLE));

        plugin.getStorage().loadPlayerData(player.getUniqueId()).thenAcceptAsync(playerData -> {
            if (MenuConfigValues.CASE_BUY_MENU_GLASS_ENABLED) {
                for (int i = (inventory.getSize() - 9); i < inventory.getSize(); i++) {
                    inventory.setItem(i, ItemBuilder.getGlassById(MenuConfigValues.CASE_BUY_MENU_GLASS_ID));
                }
            }

            for (MenuItem menuItem : MenuConfigValues.CASE_BUY_MENU_ITEMS) {
                if (menuItem.hasRequiredPermission(player)) {
                    ItemStack itemStack = menuItem.getItemStack(playerData);
                    for (int slot : menuItem.getSlots()) {
                        inventory.setItem(slot, itemStack);
                    }
                }
            }

            player.openInventory(inventory);
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Opens the confirmation menu for purchasing a case.
     *
     * @param player The player who is confirming the purchase.
     * @param crate The case to purchase.
     * @param openDirectly {@code true} if the case should be opened immediately; {@code false} otherwise.
     */
    public static void openConfirmCaseBuyMenu(Player player, CaseImpl crate, boolean openDirectly) {
        Inventory inventory = Bukkit.createInventory(new CustomInventoryHolder("confirm-case-buy-menu:" + crate.getCaseId() + ":" + crate.getPrice() + ":" + openDirectly), MenuConfigValues.CONFIRM_CASE_BUY_MENU_SIZE, MiniMessage.miniMessage().deserialize(MenuConfigValues.CONFIRM_CASE_BUY_MENU_TITLE
                .replace("{case_name}", crate.getDisplayName())));

        plugin.getStorage().loadPlayerData(player.getUniqueId()).thenAcceptAsync(playerData -> {
            if (MenuConfigValues.CONFIRM_CASE_BUY_MENU_GLASS_ENABLED) {
                for (int i = (inventory.getSize() - 9); i < inventory.getSize(); i++) {
                    inventory.setItem(i, ItemBuilder.getGlassById(MenuConfigValues.CONFIRM_CASE_BUY_MENU_GLASS_ID));
                }
            }

            for (MenuItem menuItem : MenuConfigValues.CONFIRM_CASE_BUY_MENU_ITEMS) {
                if (menuItem.hasRequiredPermission(player)) {
                    ItemStack itemStack = menuItem.getItemStack(playerData, crate, crate.getPrice());
                    for (int slot : menuItem.getSlots()) {
                        inventory.setItem(slot, itemStack);
                    }
                }
            }

            player.openInventory(inventory);
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Opens the case preview menu for a specific case and page. <br>
     * Displays available rewards and handles pagination.
     *
     * @param player The player to open the preview for.
     * @param crate The case to preview.
     * @param page The page number to display (zero-based).
     * @param fromDirectCaseBlock {@code true} if the menu is opened from a direct case block interaction; {@code false} otherwise.
     */
    public static void openCasePreviewMenu(Player player, CaseImpl crate, int page, boolean fromDirectCaseBlock) {
        Inventory inventory = Bukkit.createInventory(new CustomInventoryHolder("case-preview:" + crate.getCaseId() + ":" + page + ":" + fromDirectCaseBlock), MenuConfigValues.CASE_PREVIEW_MENU_SIZE, MiniMessage.miniMessage().deserialize(MenuConfigValues.CASE_PREVIEW_MENU_TITLE
                .replace("{case_name}", crate.getDisplayName())
                .replace("{current_page}", String.valueOf(page + 1))
                .replace("{max_page}", String.valueOf(getMaxPage(crate) + 1))));

        if (MenuConfigValues.CASE_PREVIEW_MENU_GLASS_ENABLED) {
            for (int blocked : MenuConfigValues.CASE_PREVIEW_MENU_BLOCKED_SLOTS) {
                inventory.setItem(blocked, ItemBuilder.getGlassById(MenuConfigValues.CASE_PREVIEW_MENU_GLASS_ID));
            }
        }

        for (MenuItem menuItem : MenuConfigValues.CASE_PREVIEW_MENU_ITEMS) {
            if (switch (menuItem.getAction().toLowerCase()) {
                case "next-page" -> getMaxPage(crate) > page;
                case "previous-page" -> page > 0;
                default -> true;
            } || !menuItem.doesOnlyAppearIfPageExists()) {
                if (menuItem.hasRequiredPermission(player)) {
                    if (!menuItem.doesAppearInDirectCaseBlocks() && fromDirectCaseBlock) {
                        continue;
                    }

                    ItemStack itemStack = menuItem.getItemStack();
                    for (int slot : menuItem.getSlots()) {
                        inventory.setItem(slot, itemStack);
                    }
                }
            }
        }

        List<CaseRewardImpl> rewards = crate.getRewards();
        if (SettingsConfigValues.CASE_PREVIEW_HIDE_NOT_AVAILABLE_REWARDS) {
            rewards = rewards.stream().filter(r -> !(r.isLimited() && !r.isAvailable())).toList();
        }

        int slotsPerPage = MenuConfigValues.CASE_PREVIEW_MENU_SIZE - MenuConfigValues.CASE_PREVIEW_MENU_BLOCKED_SLOTS.size();
        int fromIndex = page * slotsPerPage;
        int toIndex = Math.min(fromIndex + slotsPerPage, rewards.size());

        List<CaseRewardImpl> caseRewardsOnThisPage = rewards.subList(fromIndex, toIndex);

        List<Integer> freeSlots = IntStream.range(0, inventory.getSize()).filter(i -> !MenuConfigValues.CASE_PREVIEW_MENU_BLOCKED_SLOTS.contains(i)).boxed().toList();

        for (int i = 0; i < caseRewardsOnThisPage.size() && i < freeSlots.size(); i++) {
            int slot = freeSlots.get(i);
            CaseRewardImpl reward = caseRewardsOnThisPage.get(i);
            ItemStack itemStack = reward.getItemStack().clone();

            if (reward.isLimited() && !MenuConfigValues.CASE_PREVIEW_MENU_REWARD_ITEMS_LIMITED_LORE.isEmpty()) {
                List<Component> lore = new ArrayList<>();

                if (itemStack.lore() != null) {
                    lore.addAll(Objects.requireNonNull(itemStack.lore()));
                }

                lore.addAll(MenuConfigValues.CASE_PREVIEW_MENU_REWARD_ITEMS_LIMITED_LORE.stream()
                        .map(line -> line.replace("{available}", String.valueOf(reward.getRemainingDraws()))
                                .replace("{max_available}", String.valueOf(reward.getMaxDraws()))
                                .replace("{chance}", String.valueOf(reward.getChance())))
                        .map(GUIManager::deserializeLoreLine).toList());

                itemStack = new ItemBuilder(itemStack).setLore(lore).build();
            } else if (!reward.isLimited() && !MenuConfigValues.CASE_PREVIEW_MENU_REWARD_ITEMS_UNLIMITED_LORE.isEmpty()) {
                List<Component> lore = new ArrayList<>();

                if (itemStack.lore() != null) {
                    lore.addAll(Objects.requireNonNull(itemStack.lore()));
                }

                lore.addAll(MenuConfigValues.CASE_PREVIEW_MENU_REWARD_ITEMS_UNLIMITED_LORE.stream().map(line -> line.replace("{chance}", String.valueOf(reward.getChance()))).map(GUIManager::deserializeLoreLine).toList());

                itemStack = new ItemBuilder(itemStack).setLore(lore).build();
            }

            inventory.setItem(slot, itemStack);
        }

        player.openInventory(inventory);
    }

    /**
     * Returns the maximum page index for the given case preview menu.
     *
     * @param crate The case to calculate the maximum page for.
     * @return The zero-based index of the last page, or {@code -1} if no rewards are available.
     */
    public static int getMaxPage(CaseImpl crate) {
        int slotsPerPage = MenuConfigValues.CASE_PREVIEW_MENU_SIZE - MenuConfigValues.CASE_PREVIEW_MENU_BLOCKED_SLOTS.size();

        if (slotsPerPage <= 0) {
            return -1;
        }

        List<CaseRewardImpl> rewards = crate.getRewards();
        if (SettingsConfigValues.CASE_PREVIEW_HIDE_NOT_AVAILABLE_REWARDS) {
            rewards = rewards.stream().filter(reward -> !(reward.isLimited() && !reward.isAvailable())).toList();
        }

        if (rewards.isEmpty()) {
            return -1;
        }

        return (rewards.size() - 1) / slotsPerPage;
    }

    /**
     * Deserializes a single line of lore text into a {@link Component} using MiniMessage.
     * Ensures the text is not italicized by default.
     *
     * @param line The lore line to deserialize.
     * @return The deserialized Component.
     */
    private static Component deserializeLoreLine(String line) {
        return MiniMessage.miniMessage().deserialize(line).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
}