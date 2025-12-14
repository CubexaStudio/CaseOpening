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
package net.cubexa.caseopening.cases;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import net.cubexa.caseapi.events.CaseOpenCompleteEvent;
import net.cubexa.caseapi.events.CaseOpenEvent;
import net.cubexa.caseapi.events.CaseRewardAnnounceEvent;
import net.cubexa.caseapi.events.FailedCaseOpenEvent;
import net.cubexa.caseapi.models.Case;
import net.cubexa.caseapi.models.CaseReward;
import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.animations.CaseSpinAnimation;
import net.cubexa.caseopening.cases.rewards.CaseRewardImpl;
import net.cubexa.caseopening.cases.rewards.types.PermissionCaseReward;
import net.cubexa.caseopening.configs.values.MenuConfigValues;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.hooks.LuckPermsManager;
import net.cubexa.caseopening.hooks.VaultManager;
import net.cubexa.caseopening.players.PlayerData;
import net.cubexa.caseopening.utils.itemstack.Base64ItemStackConverter;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;

/**
 * Represents a {@link Case} in the CaseOpening system. <br>
 * Handles rewards, case openings, and broadcasting messages.
 */
public class CaseImpl implements Case {

    private final CaseOpeningPlugin plugin;
    private final GsonComponentSerializer gsonComponentSerializer;

    private final String caseId;
    private final String displayName;
    private final ItemStack itemStack;
    private final int price;
    private final boolean withGlowing;
    private final String permission;
    private final List<CaseRewardImpl> rewards;

    /**
     * Creates a new {@link CaseImpl} with the specified properties and rewards.
     *
     * @param caseId The unique identifier of the case.
     * @param displayName The display name of the case.
     * @param itemStack The {@link ItemStack} representing the case.
     * @param price The price of the case in in-game currency.
     * @param withGlowing {@code true} if the case item should have a glowing effect; {@code false} otherwise.
     * @param permission The permission required to open the case.
     * @param rewards The list of {@link CaseRewardImpl} associated with the case.
     */
    public CaseImpl(String caseId, String displayName, ItemStack itemStack, int price, boolean withGlowing, String permission, List<CaseRewardImpl> rewards) {
        this.plugin = CaseOpeningPlugin.getInstance();
        this.gsonComponentSerializer = GsonComponentSerializer.gson();
        this.caseId = caseId;
        this.displayName = displayName;
        this.itemStack = itemStack.clone();
        this.price = price;
        this.withGlowing = withGlowing;
        this.permission = permission;
        this.rewards = rewards;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCaseId() {
        return caseId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the {@link ItemStack} representing the case.
     *
     * @return The case item stack.
     */
    public ItemStack getItemStack() {
        return itemStack;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getItemStackBase64() {
        return Base64ItemStackConverter.encode(itemStack);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getPrice() {
        return price;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isWithGlowing() {
        return withGlowing;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPermission() {
        return permission;
    }

    /**
     * Returns a list of {@link CaseRewardImpl} contained in this case.
     *
     * @return The list of case rewards.
     */
    public List<CaseRewardImpl> getRewards() {
        return rewards;
    }

    /**
     * Adds a {@link CaseRewardImpl} to this case and sets its index automatically.
     *
     * @param caseReward The {@link CaseRewardImpl} to add.
     */
    public void addCaseReward(CaseRewardImpl caseReward) {
        int index = rewards.size();
        caseReward.setIndex(index);
        rewards.add(caseReward);
    }

    /**
     * Removes a {@link CaseRewardImpl} from this case and updates the indexes of subsequent rewards.
     *
     * @param index The index of the {@link CaseRewardImpl} to remove.
     */
    public void removeCaseReward(int index) {
        rewards.remove(index);
        for (int i = index; i < rewards.size(); i++) {
            rewards.get(i).setIndex(i);
        }
    }

    /**
     * Opens this case for the specified {@link Player} and updates {@link PlayerData}. <br>
     * Handles reward selection, animations, and broadcasts if enabled.
     *
     * @param player The {@link Player} opening the case.
     * @param playerData The {@link PlayerData} of the player.
     * @param withoutRemove {@code true} if the case should not be removed from the player; {@code false} otherwise.
     */
    public void open(Player player, PlayerData playerData, boolean withoutRemove) {
        List<CaseRewardImpl> possibleCaseRewards = rewards.stream().filter(reward -> !reward.isLimited() || reward.isAvailable()).toList();

        if (possibleCaseRewards.isEmpty()) {
            player.sendMessage(MessagesUtil.getComponent("prefix").append(MessagesUtil.getComponent("open-case.no-rewards")));
            return;
        }

        if (!withoutRemove) {
            playerData.removeCases(caseId, 1);
            plugin.getStorage().savePlayerData(playerData).thenAcceptAsync(unused -> proceedWithCaseOpening(player, possibleCaseRewards), Bukkit.getScheduler().getMainThreadExecutor(plugin));
        } else {
            proceedWithCaseOpening(player, possibleCaseRewards);
        }
    }

    /**
     * Picks a reward from the list of possible {@link CaseRewardImpl} and proceeds with animations and granting the reward.
     *
     * @param player The {@link Player} opening the case.
     * @param possibleCaseRewards The list of possible case rewards for this opening.
     */
    private void proceedWithCaseOpening(Player player, List<CaseRewardImpl> possibleCaseRewards) {
        UUID playerUuid = player.getUniqueId();

        if (plugin.getCaseManager().callCaseOpenEvent(new CaseOpenEvent(playerUuid, this))) {
            return;
        }

        double randomValue = Math.random() * 100;
        double totalChance = getTotalChance(possibleCaseRewards);
        final CaseRewardImpl winningCaseReward = pickReward(possibleCaseRewards, randomValue, totalChance);

        if (winningCaseReward == null) {
            plugin.getCaseManager().callFailedCaseOpenEvent(new FailedCaseOpenEvent(playerUuid, this));
            Debug.error("(CaseImpl) Failed to pick a reward for case '" + getCaseId() + "': random value '" + randomValue + "' did not match any reward (player: " + player.getName() + ")");
            return;
        }

        new CaseSpinAnimation(player, this, winningCaseReward).start(possibleCaseRewards, unused -> {

            if (MenuConfigValues.CASE_SPIN_MENU_SOUNDS_WIN != null) {
                player.playSound(player.getLocation(), MenuConfigValues.CASE_SPIN_MENU_SOUNDS_WIN, 1.0f, 1.0f);
            }

            if (winningCaseReward.isLimited()) {
                winningCaseReward.reduceRemainingDraws();
                plugin.getStorage().saveCase(this);
            }

            ItemStack winningCaseRewardItemStack = winningCaseReward.getItemStack();

            boolean[] shouldNotContinue = {false};
            switch (winningCaseReward.getType()) {
                case ITEM -> player.getInventory().addItem(winningCaseRewardItemStack);
                case GEMS -> plugin.getStorage().loadPlayerData(playerUuid).thenAccept(gemsPlayerData -> {
                    gemsPlayerData.addGems(winningCaseReward.getGemsAmount());
                    plugin.getStorage().savePlayerData(gemsPlayerData);
                });
                case MONEY -> {
                    EconomyResponse economyResponse = VaultManager.addMoney(player, winningCaseReward.getMoneyAmount());
                    if (economyResponse == null || !economyResponse.transactionSuccess()) {
                        shouldNotContinue[0] = true;
                        plugin.getCaseManager().callFailedCaseOpenEvent(new FailedCaseOpenEvent(playerUuid, this));
                        Debug.error("(CaseImpl) Failed to add money via Vault to the player '" + player.getName() + "': " + (economyResponse == null ? "null" : economyResponse.errorMessage));
                    }
                }
                case PERMISSION -> {
                    try {
                        LuckPermsManager.setPermission(this, player, (PermissionCaseReward) winningCaseReward, shouldNotContinue);
                    } catch (NoClassDefFoundError e) {
                        shouldNotContinue[0] = true;
                        plugin.getCaseManager().callFailedCaseOpenEvent(new FailedCaseOpenEvent(playerUuid, this));
                        Debug.error("(CaseImpl) " + player.getName() + " has drawn a permission case reward, but the LuckPerms hook is not enabled");
                    }
                }
                case COMMAND -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), winningCaseReward.getCommand().replace("%player%", player.getName()).replace("{player}", player.getName()));
            }

            if (shouldNotContinue[0]) {
                return;
            }

            Component wonCaseRewardItemName;
            if (winningCaseRewardItemStack.getItemMeta() == null || !winningCaseRewardItemStack.getItemMeta().hasDisplayName()) {
                Material wonItemMaterial = winningCaseRewardItemStack.getType();
                wonCaseRewardItemName = Component.translatable((wonItemMaterial.isBlock() ? "block.minecraft." : "item.minecraft.") + wonItemMaterial.name().toLowerCase());
            } else {
                wonCaseRewardItemName = winningCaseRewardItemStack.displayName();
            }

            player.sendMessage(MessagesUtil.getComponent("prefix").append(MessagesUtil.getComponent("open-case.private-win-message")
                    .replaceText(TextReplacementConfig.builder().matchLiteral("{name}").replacement(wonCaseRewardItemName).build())));

            if (winningCaseReward.isWithBroadcastMessage()) {
                CaseRewardAnnounceEvent caseRewardAnnounceEvent = new CaseRewardAnnounceEvent(playerUuid, this, winningCaseReward, MessagesUtil.getRaw("open-case.broadcast-win-message"));
                if (!plugin.getCaseManager().callCaseRewardAnnounceEvent(caseRewardAnnounceEvent)) {
                    Component broadcastMessage = MiniMessage.miniMessage().deserialize(caseRewardAnnounceEvent.getAnnounceMessage().replace("{player}", player.getName()))
                            .replaceText(TextReplacementConfig.builder().matchLiteral("{name}").replacement(wonCaseRewardItemName).build());

                    if (SettingsConfigValues.PROXY_WIDE_REWARD_BROADCAST_ENABLED) {
                        sendProxyWideRewardAnnouncement(player, broadcastMessage);
                    } else {
                        for (Player targetPlayer : Bukkit.getOnlinePlayers()) {
                            targetPlayer.sendMessage(broadcastMessage);
                        }
                    }
                }
            }

            plugin.getStorage().loadPlayerData(playerUuid).thenAccept(statisticsPlayerData -> {
                statisticsPlayerData.incrementCasesOpened();
                plugin.getStorage().savePlayerData(statisticsPlayerData);
            });

            plugin.getCaseManager().callCaseOpenCompleteEvent(new CaseOpenCompleteEvent(playerUuid, this, winningCaseReward));
        });
    }

    /**
     * Calculates the total chance sum of the given list of {@link CaseRewardImpl}.
     * <p>
     * Returns {@code 1} if the total is less than or equal to zero to avoid division by zero.
     *
     * @param possibleCaseRewards The list of rewards.
     * @return The total chance sum.
     */
    private double getTotalChance(List<CaseRewardImpl> possibleCaseRewards) {
        double totalChance = 0.0;

        for (CaseReward reward : possibleCaseRewards) {
            totalChance += reward.getChance();
        }

        return totalChance <= 0 ? 1 : totalChance;
    }

    /**
     * Picks a single {@link CaseRewardImpl} based on a random value and total chance.
     *
     * @param possibleRewards The list of possible case rewards.
     * @param randomValue The random value used to determine the reward.
     * @param totalChance The total chance of all rewards combined.
     * @return The selected {@link CaseRewardImpl}, or {@code null} if no reward matches the random value.
     */
    private CaseRewardImpl pickReward(List<CaseRewardImpl> possibleRewards, double randomValue, double totalChance) {
        double cumulativeChance = 0.0;

        for (CaseRewardImpl reward : possibleRewards) {
            cumulativeChance += reward.getWinChance(totalChance);
            if (randomValue <= cumulativeChance) {
                return reward;
            }
        }

        return null;
    }

    /**
     * Sends a proxy-wide reward announcement to all players across servers if enabled.
     *
     * @param player The {@link Player} triggering the announcement.
     * @param broadcastMessage The {@link Component} message to broadcast.
     */
    private void sendProxyWideRewardAnnouncement(Player player, Component broadcastMessage) {
        ByteArrayDataOutput byteArrayDataOutput = ByteStreams.newDataOutput();

        byteArrayDataOutput.writeUTF("MessageRaw");
        byteArrayDataOutput.writeUTF("ALL");
        byteArrayDataOutput.writeUTF(gsonComponentSerializer.serializeOr(broadcastMessage, "{\"text\":\"null\"}"));

        player.sendPluginMessage(plugin, "BungeeCord", byteArrayDataOutput.toByteArray());
    }
}