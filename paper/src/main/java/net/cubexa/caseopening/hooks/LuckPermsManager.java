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

import net.cubexa.caseapi.events.FailedCaseOpenEvent;
import net.cubexa.caseapi.models.DurationUnit;
import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.cases.rewards.types.PermissionCaseReward;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.utils.ValueChecker;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.types.PermissionNode;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.UUID;

/**
 * Manager class for interacting with the LuckPerms plugin.
 * <p>
 * Provides utility methods to add permissions to players as rewards from cases. <br>
 * Supports handling alternative rewards if the player already has the permission.
 */
public class LuckPermsManager {

    private static CaseOpeningPlugin plugin;
    private static LuckPerms luckPermsAPI;

    /**
     * Initializes the LuckPerms API provider.
     *
     * @return {@code true} if LuckPerms is enabled and the provider is successfully registered; {@code false} otherwise.
     */
    public static boolean init() {
        plugin = CaseOpeningPlugin.getInstance();
        if (!Bukkit.getPluginManager().isPluginEnabled("LuckPerms")) {
            return false;
        }

        RegisteredServiceProvider<LuckPerms> registeredServiceProvider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (registeredServiceProvider == null) {
            return false;
        }

        luckPermsAPI = registeredServiceProvider.getProvider();
        return true;
    }

    /**
     * Grants a permission to a player using LuckPerms as a case reward.
     * <p>
     * If the player already has the permission, an alternative reward is given if configured. <br>
     * Handles failure by calling a {@link FailedCaseOpenEvent} and logging an error.
     *
     * @param crate The {@link CaseImpl} being opened.
     * @param player The {@link Player} receiving the permission.
     * @param permissionCaseReward The permission reward details.
     * @param shouldNotContinue A boolean array to indicate whether subsequent reward logic should stop.
     */
    public static void setPermission(CaseImpl crate, Player player, PermissionCaseReward permissionCaseReward, boolean[] shouldNotContinue) {
        UUID playerUuid = player.getUniqueId();

        if (luckPermsAPI != null) {
            String permission = permissionCaseReward.getPermission();
            User user = luckPermsAPI.getPlayerAdapter(Player.class).getUser(player);

            boolean alreadyHasPermission = false;
            for (Node node : user.getNodes()) {
                if (!(node instanceof PermissionNode permissionNode)) {
                    continue;
                }

                if (permissionNode.getPermission().equalsIgnoreCase(permission) && permissionNode.getValue()) {
                    alreadyHasPermission = true;
                    break;
                }
            }

            if (alreadyHasPermission) {
                String caseId = crate.getCaseId();
                SettingsConfigValues.AlternativeCaseReward alternativeCaseReward = SettingsConfigValues.ALTERNATIVE_CASE_REWARDS.get(caseId);

                if (alternativeCaseReward != null) {
                    shouldNotContinue[0] = true;
                    handleAlternativeReward(player, playerUuid, crate, caseId, alternativeCaseReward);
                    return;
                }
            }

            PermissionNode.Builder permissionNodeBuilder = PermissionNode.builder(permission);

            if (!permissionCaseReward.getPermissionDurationUnit().equals(DurationUnit.INFINITE)) {
                permissionNodeBuilder.expiry(permissionCaseReward.getPermissionDuration());
            }

            user.data().add(permissionNodeBuilder.build());

            luckPermsAPI.getUserManager().saveUser(user);
            return;
        }

        shouldNotContinue[0] = true;
        plugin.getCaseManager().callFailedCaseOpenEvent(new FailedCaseOpenEvent(playerUuid, crate));
        Debug.error("(LuckPermsManager) Failed to add permission via LuckPerms to the player '" + player.getName() + "': luckPermsAPI == null");
    }

    /**
     * Handles alternative rewards if a player already has the permission from a case.
     *
     * @param player The {@link Player} receiving the alternative reward.
     * @param playerUuid The UUID of the player.
     * @param crate The case being opened.
     * @param caseId The ID of the case.
     * @param alternativeCaseReward The alternative reward configuration.
     */
    private static void handleAlternativeReward(Player player, UUID playerUuid, CaseImpl crate, String caseId, SettingsConfigValues.AlternativeCaseReward alternativeCaseReward) {
        switch (alternativeCaseReward.type().toUpperCase()) {
            case "CASE" -> plugin.getStorage().loadPlayerData(playerUuid).thenAccept(playerData -> {
                playerData.addCases(alternativeCaseReward.value(), 1);
                plugin.getStorage().savePlayerData(playerData);
            });

            case "GEMS" -> {
                if (!ValueChecker.isValidInt(alternativeCaseReward.value(), true)) {
                    plugin.getCaseManager().callFailedCaseOpenEvent(new FailedCaseOpenEvent(playerUuid, crate));
                    Debug.error("(LuckPermsManager) Failed to give '" + player.getName() + "' gems as an alternative reward: '" + alternativeCaseReward.value() + "' is not a valid number (" + caseId + ")");
                    return;
                }

                int gemsAmount = Integer.parseInt(alternativeCaseReward.value());
                plugin.getStorage().loadPlayerData(playerUuid).thenAccept(playerData -> {
                    playerData.addGems(gemsAmount);
                    plugin.getStorage().savePlayerData(playerData);
                });
            }

            case "MONEY" -> {
                if (!ValueChecker.isValidDouble(alternativeCaseReward.value(), true)) {
                    Debug.error("(LuckPermsManager) Failed to give '" + player.getName() + "' money as an alternative reward: '" + alternativeCaseReward.value() + "' is not a valid number (" + caseId + ")");
                    return;
                }

                double moneyAmount = Double.parseDouble(alternativeCaseReward.value());
                EconomyResponse economyResponse = VaultManager.addMoney(player, moneyAmount);

                if (economyResponse == null || !economyResponse.transactionSuccess()) {
                    plugin.getCaseManager().callFailedCaseOpenEvent(new FailedCaseOpenEvent(playerUuid, crate));
                    Debug.error("(LuckPermsManager) Failed to add money via Vault to the player '" + player.getName() + "' as an alternative reward: " + (economyResponse == null ? "null" : economyResponse.errorMessage) + "(" + caseId + ")");
                }
            }

            case "COMMAND" -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), alternativeCaseReward.value().replace("%player%", player.getName()).replace("{player}", player.getName()));
        }

        player.sendMessage(MiniMessage.miniMessage().deserialize(alternativeCaseReward.message()));
    }
}