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
import net.cubexa.caseopening.utils.itemstack.Base64ItemStackConverter;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Represents the main command for managing the {@link CaseOpeningPlugin}. <br>
 * Handles sub-commands like {@code reload}, {@code debug}, and {@code base64}.
 */
public class CaseOpeningCommand extends Command {

    private final CaseOpeningPlugin plugin;

    private final String PERMISSION;

    /**
     * Creates a new {@link CaseOpeningCommand} and sets aliases, description, usage, and permission.
     */
    public CaseOpeningCommand() {
        super(SettingsConfigValues.COMMAND_CASEOPENING_NAMES.get(0));
        this.plugin = CaseOpeningPlugin.getInstance();
        List<String> commandNames = new ArrayList<>(SettingsConfigValues.COMMAND_CASEOPENING_NAMES);
        commandNames.remove(0);
        setAliases(commandNames);
        setDescription(SettingsConfigValues.COMMAND_CASEOPENING_DESCRIPTION);
        setUsage(SettingsConfigValues.COMMAND_CASEOPENING_USAGE);
        this.PERMISSION = SettingsConfigValues.COMMAND_CASEOPENING_PERMISSION;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        Component prefix = MessagesUtil.getComponent("prefix");
        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("no-permission", "{perm}", PERMISSION)));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> handleReload(sender, prefix);
            case "debug" -> handleDebug(sender, prefix);
            case "base64" -> handleBase64(sender, prefix);
            case "help" -> handleHelp(sender, prefix);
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
        if (!sender.hasPermission(PERMISSION)) return List.of();
        return args.length == 1 ? Stream.of("reload", "debug", "base64", "help").filter(subCommand -> subCommand.startsWith(args[0].toLowerCase())).toList() : List.of();
    }

    /**
     * Handles the {@code reload} sub-command to reload the plugin.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleReload(CommandSender sender, Component prefix) {
        plugin.reloadPlugin();
        sender.sendMessage(prefix.append(MessagesUtil.getComponent("caseopening-command.reloaded")));
    }

    /**
     * Handles the {@code debug} sub-command to upload debug information.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleDebug(CommandSender sender, Component prefix) {
        if (!SettingsConfigValues.DEBUG_ENABLED) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("caseopening-command.debug.disabled")));
            return;
        }

        plugin.getDebug().uploadDebug().thenAccept(url -> sender.sendMessage(prefix.append(MessagesUtil.getComponent("caseopening-command.debug.success", "{url}", url))));
    }

    /**
     * Handles the {@code base64} sub-command to convert the item in the player's main hand into Base64.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleBase64(CommandSender sender, Component prefix) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("no-player")));
            return;
        }

        ItemStack itemInMainHand = player.getInventory().getItemInMainHand();
        if (itemInMainHand.getType().equals(Material.AIR)) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("caseopening-command.base64.no-item-in-mainhand")));
            return;
        }

        player.sendMessage(prefix.append(MessagesUtil.getComponent("caseopening-command.base64.converted-into-base64", "{base64}", Base64ItemStackConverter.encode(itemInMainHand))));
    }

    /**
     * Handles the {@code help} sub-command by sending the documentation and Discord server links to the command sender.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleHelp(CommandSender sender, Component prefix) {
        sender.sendMessage(prefix.append(MessagesUtil.getComponent("caseopening-command.help", "{documentation_url}", "https://cubexa.net/docs/caseopening", "{discord_url}", "https://cubexa.net/discord")));
    }
}