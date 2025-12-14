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
package net.cubexa.caseopening.commands;

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.storage.Storage;
import net.cubexa.caseopening.utils.ValueChecker;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.cubexa.caseopening.utils.messages.TextFormatUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Represents the command for managing and viewing gems of the {@link CaseOpeningPlugin}.
 * <p>
 * Players with the player permission can check their own gems,
 * while administrators with the admin permission can set, add,
 * or remove gems from other players.
 */
public class GemsCommand extends Command {

    private final Storage storage;

    private final String ADMIN_PERMISSION;
    private final String PLAYER_PERMISSION;

    /**
     * Creates a new {@link GemsCommand} and sets aliases, description, usage, and permission.
     */
    public GemsCommand() {
        super(SettingsConfigValues.COMMAND_GEMS_NAMES.get(0));
        this.storage = CaseOpeningPlugin.getInstance().getStorage();
        List<String> commandNames = new ArrayList<>(SettingsConfigValues.COMMAND_GEMS_NAMES);
        commandNames.remove(0);
        setAliases(commandNames);
        setDescription(SettingsConfigValues.COMMAND_GEMS_DESCRIPTION);
        setUsage(SettingsConfigValues.COMMAND_GEMS_USAGE);
        this.ADMIN_PERMISSION = SettingsConfigValues.COMMAND_GEMS_ADMIN_PERMISSION;
        this.PLAYER_PERMISSION = SettingsConfigValues.COMMAND_GEMS_PLAYER_PERMISSION;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        Component prefix = MessagesUtil.getComponent("prefix");
        if (args.length == 0) {
            handleSeeOwnGems(sender, prefix);
            return true;
        }

        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("no-permission", "{perm}", ADMIN_PERMISSION)));
            return true;
        }

        if (args.length != 3) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "set" -> handleSetGems(sender, args, prefix);
            case "add" -> handleAddGems(sender, args, prefix);
            case "remove" -> handleRemoveGems(sender, args, prefix);
            default -> sender.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
        }

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NotNull
    public List<String> tabComplete(@NotNull CommandSender sender, @NotNull String alias, @NotNull String @NotNull [] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            return List.of();
        }

        if (args.length == 1) {
            return Stream.of("set", "add", "remove").filter(subCommand -> subCommand.startsWith(args[0].toLowerCase())).toList();
        }

        if (args.length == 2) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase())).toList();
        }

        if (args.length == 3) {
            return List.of("AMOUNT");
        }

        return List.of();
    }

    /**
     * Handles showing the amount of gems the executing player has.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleSeeOwnGems(CommandSender sender, Component prefix) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("no-player")));
            return;
        }

        if (!player.hasPermission(PLAYER_PERMISSION)) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("no-permission", "{perm}", PLAYER_PERMISSION)));
            return;
        }

        storage.loadPlayerData(player.getUniqueId()).thenAccept(playerData -> {
            int jewelry = playerData.getGems();
            player.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.see-gems", "{amount}", TextFormatUtil.getFormattedGems(jewelry), "{currency}", TextFormatUtil.getGemsUnit(jewelry))));
        });
    }

    /**
     * Handles setting a player's gems to a specific amount.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleSetGems(CommandSender sender, String[] args, Component prefix) {
        if (!ValueChecker.isValidInt(args[2], false)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.set-gems.invalid-amount", "{input}", args[2])));
            return;
        }

        int amount = Integer.parseInt(args[2]);
        OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(args[1]);
        if (!targetPlayer.hasPlayedBefore() && !targetPlayer.isOnline()) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.set-gems.player-never-online", "{player}", args[1])));
            return;
        }

        storage.loadPlayerData(targetPlayer.getUniqueId()).thenAccept(playerData -> {
            playerData.setGems(amount);
            storage.savePlayerData(playerData).thenAccept(unused -> {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.set-gems.success", "{player}", targetPlayer.getName(), "{amount}", TextFormatUtil.getFormattedGems(amount), "{currency}", TextFormatUtil.getGemsUnit(amount))));
            });
        });
    }

    /**
     * Handles adding gems to a player's balance.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleAddGems(CommandSender sender, String[] args, Component prefix) {
        if (!ValueChecker.isValidInt(args[2], true)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.add-gems.invalid-amount", "{input}", args[2])));
            return;
        }

        int amount = Integer.parseInt(args[2]);
        OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(args[1]);
        if (!targetPlayer.hasPlayedBefore() && !targetPlayer.isOnline()) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.add-gems.player-never-online", "{player}", args[1])));
            return;
        }

        storage.loadPlayerData(targetPlayer.getUniqueId()).thenAccept(playerData -> {
            int newAmount = playerData.getGems() + amount;

            if (newAmount < 0) {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.add-gems.would-reach-over-maximum", "{player}", targetPlayer.getName())));
                return;
            }

            playerData.addGems(amount);

            storage.savePlayerData(playerData).thenAccept(unused -> {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.add-gems.success", "{added_amount}", TextFormatUtil.getFormattedGems(amount), "{added_currency}", TextFormatUtil.getGemsUnit(amount),
                        "{player}", targetPlayer.getName(), "{amount}", TextFormatUtil.getFormattedGems(newAmount), "{currency}", TextFormatUtil.getGemsUnit(newAmount))));
            });
        });
    }

    /**
     * Handles removing gems from a player's balance.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleRemoveGems(CommandSender sender, String[] args, Component prefix) {
        if (!ValueChecker.isValidInt(args[2], true)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.remove-gems.invalid-amount", "{input}", args[2])));
            return;
        }

        OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(args[1]);
        if (!targetPlayer.hasPlayedBefore() && !targetPlayer.isOnline()) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.remove-gems.player-never-online", "{player}", args[1])));
            return;
        }

        int amount = Integer.parseInt(args[2]);
        storage.loadPlayerData(targetPlayer.getUniqueId()).thenAccept(playerData -> {
            int newAmount = playerData.getGems() - amount;
            if (newAmount >= 0) {
                playerData.removeGems(amount);
                storage.savePlayerData(playerData).thenAccept(unused -> {
                    sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.remove-gems.success", "{removed_amount}", TextFormatUtil.getFormattedGems(amount), "{removed_currency}", TextFormatUtil.getGemsUnit(amount),
                        "{player}", targetPlayer.getName(), "{amount}", TextFormatUtil.getFormattedGems(newAmount), "{currency}", TextFormatUtil.getGemsUnit(newAmount))));
                });
            } else {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("gems-command.remove-gems.would-drop-into-negative", "{player}", targetPlayer.getName())));
            }
        });
    }
}