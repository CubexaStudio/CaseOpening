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
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;

/**
 * Represents a {@link Case} in the CaseOpening system. Handles rewards,
 * case openings, and broadcasting messages.
 */
public class CaseImpl implements Case {

    private final CaseOpeningPlugin plugin;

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
     * @param withGlowing {@code true} if the case item should have a glowing effect.
     * @param permission The permission required to open the case.
     * @param rewards The list of {@link CaseRewardImpl} associated with the case.
     */
    public CaseImpl(String caseId, String displayName, ItemStack itemStack, int price, boolean withGlowing, String permission, List<CaseRewardImpl> rewards) {
        this.plugin = CaseOpeningPlugin.getInstance();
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
     * @param withoutRemove {@code true} if the case should not be removed from the player, {@code false} otherwise.
     */
    public void open(Player player, PlayerData playerData, boolean withoutRemove) {
        List<CaseRewardImpl> possibleCaseRewards = rewards.stream().filter(reward -> !reward.isLimited() || reward.isAvailable()).toList();

        if (possibleCaseRewards.isEmpty()) {
            player.sendMessage(MessagesUtil.getMessage("prefix") + MessagesUtil.getMessage("open-case.no-rewards"));
            return;
        }

        if (!withoutRemove) {
            playerData.removeCases(caseId, 1);
            plugin.getStorage().savePlayerData(playerData).thenAcceptAsync(unused -> proceedWithCaseOpening(player, possibleCaseRewards), runnable -> Bukkit.getScheduler().runTask(plugin, runnable));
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
                case ITEM -> player.getInventory().addItem(winningCaseReward.getItemStack());
                case GEMS -> plugin.getStorage().loadPlayerData(playerUuid).thenAccept(gemsPlayerData -> {
                    gemsPlayerData.addGems(winningCaseReward.getGemsAmount());
                    plugin.getStorage().savePlayerData(gemsPlayerData);
                });
                case MONEY -> {
                    EconomyResponse economyResponse = VaultManager.addMoney(player, winningCaseReward.getMoneyAmount());
                    if (economyResponse == null || !economyResponse.transactionSuccess()) {
                        plugin.getCaseManager().callFailedCaseOpenEvent(new FailedCaseOpenEvent(playerUuid, this));
                        Debug.error("(CaseImpl) Failed to add money via Vault to the player '" + player.getName() + "': " + (economyResponse == null ? "null" : economyResponse.errorMessage));
                        shouldNotContinue[0] = true;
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

            BaseComponent wonCaseRewardItemNameComponent = getTranslatableComponent(winningCaseRewardItemStack);

            player.spigot().sendMessage(buildMessageWithItemName(MessagesUtil.getMessage("open-case.private-win-message"), MessagesUtil.getMessage("prefix"), wonCaseRewardItemNameComponent));

            if (winningCaseReward.isWithBroadcastMessage()) {
                CaseRewardAnnounceEvent caseRewardAnnounceEvent = new CaseRewardAnnounceEvent(playerUuid, this, winningCaseReward, MessagesUtil.getRaw("open-case.broadcast-win-message"));
                if (!plugin.getCaseManager().callCaseRewardAnnounceEvent(caseRewardAnnounceEvent)) {
                    String broadcastMessage = caseRewardAnnounceEvent.getAnnounceMessage().replace("{player}", player.getName());

                    if (SettingsConfigValues.PROXY_WIDE_REWARD_BROADCAST_ENABLED) {
                        sendProxyWideRewardAnnouncement(player, buildMessageWithItemName(broadcastMessage, MessagesUtil.getMessage("prefix"), wonCaseRewardItemNameComponent));
                    } else {
                        for (Player targetPlayer : Bukkit.getOnlinePlayers()) {
                            targetPlayer.spigot().sendMessage(buildMessageWithItemName(broadcastMessage, MessagesUtil.getMessage("prefix"), wonCaseRewardItemNameComponent));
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
     * Builds a {@link TranslatableComponent} representing the display name of the given item.
     * <p>
     * If the {@link ItemStack} has no custom display name, a translatable key of the form
     * {@code item.minecraft.<material>} or {@code block.minecraft.<material>} is used depending on whether
     * the material is a block or an item. This allows the client to automatically translate the
     * item's name based on the player's selected language. If the item has a custom display name,
     * that name is wrapped inside a {@link TranslatableComponent}.
     *
     * @param wonCaseRewardItemStack The {@link ItemStack} representing the reward item.
     * @return A {@link TranslatableComponent} containing either the translatable key for the material or the custom display name of the item.
     */
    private TranslatableComponent getTranslatableComponent(ItemStack wonCaseRewardItemStack) {
        TranslatableComponent wonItemNameComponent;

        if (wonCaseRewardItemStack.getItemMeta() == null || !wonCaseRewardItemStack.getItemMeta().hasDisplayName()) {
            Material wonCaseRewardItemStackMaterial = wonCaseRewardItemStack.getType();
            wonItemNameComponent = new TranslatableComponent((wonCaseRewardItemStackMaterial.isBlock() ? "block.minecraft." : "item.minecraft.") + wonCaseRewardItemStackMaterial.name().toLowerCase());
        } else {
            wonItemNameComponent = new TranslatableComponent(wonCaseRewardItemStack.getItemMeta().getDisplayName());
        }

        return wonItemNameComponent;
    }

    /**
     * Replaces the placeholder {@code {name}} in a raw message with the given item component.
     * <p>
     * The resulting message can be sent directly to a player using Spigot's
     * {@code player.spigot().sendMessage(...)}, and preserves the text structure
     * of the raw message.
     *
     * @param rawMessage The raw message string containing the {@code {name}} placeholder.
     * @param prefix The prefix to prepend to the message (can be an empty string).
     * @param wonCaseRewardItemNameComponent The {@link BaseComponent} representing the item name.
     * @return A {@link BaseComponent}{@code []} ready to send via Spigot.
     */
    private BaseComponent[] buildMessageWithItemName(String rawMessage, String prefix, BaseComponent wonCaseRewardItemNameComponent) {
        String[] parts = rawMessage.split("\\{name}", -1);

        ComponentBuilder builder = new ComponentBuilder();

        if (prefix != null && !prefix.isEmpty()) {
            builder.append(prefix);
        }

        if (parts.length != 0 && !parts[0].isEmpty()) {
            builder.append(parts[0]);
        }

        builder.append(wonCaseRewardItemNameComponent);

        if (parts.length > 1 && !parts[1].isEmpty()) {
            builder.append(parts[1]);
        }

        return builder.create();
    }


    /**
     * Sends a proxy-wide reward announcement to all players across servers.
     * <p>
     * The message is serialized and sent via a BungeeCord plugin message channel. This allows
     * the announcement to appear on all connected servers simultaneously.
     * </p>
     *
     * @param player The {@link Player} who triggered the announcement.
     * @param broadcastMessageComponent The message as a {@link BaseComponent}{@code []} to broadcast.
     */
    private void sendProxyWideRewardAnnouncement(Player player, BaseComponent[] broadcastMessageComponent) {
        ByteArrayDataOutput byteArrayDataOutput = ByteStreams.newDataOutput();

        byteArrayDataOutput.writeUTF("MessageRaw");
        byteArrayDataOutput.writeUTF("ALL");
        byteArrayDataOutput.writeUTF(ComponentSerializer.toString(broadcastMessageComponent));

        player.sendPluginMessage(plugin, "BungeeCord", byteArrayDataOutput.toByteArray());
    }
}