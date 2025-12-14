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
import java.util.Map;

/**
 * Represents the command for viewing statistics of the {@link CaseOpeningPlugin}. <br>
 * Provides server-wide statistics and player-specific statistics.
 */
public class StatisticsCommand extends Command {

    private final CaseOpeningPlugin plugin;

    private final String PERMISSION;

    /**
     * Creates a new {@link StatisticsCommand} and sets aliases, description, usage, and permission.
     */
    public StatisticsCommand() {
        super(SettingsConfigValues.COMMAND_STATISTICS_NAMES.get(0));
        this.plugin = CaseOpeningPlugin.getInstance();
        List<String> commandNames = new ArrayList<>(SettingsConfigValues.COMMAND_STATISTICS_NAMES);
        commandNames.remove(0);
        setAliases(commandNames);
        setDescription(SettingsConfigValues.COMMAND_STATISTICS_DESCRIPTION);
        setUsage(SettingsConfigValues.COMMAND_STATISTICS_USAGE);
        this.PERMISSION = SettingsConfigValues.COMMAND_STATISTICS_PERMISSION;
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
            plugin.getStorage().loadTotalCasesOpened().thenAccept(totalCasesOpened -> sender.sendMessage(prefix.append(MessagesUtil.getComponent("statistics-command.see-statistics-of-server", "{total_cases_opened}", TextFormatUtil.getFormattedCases(totalCasesOpened), "{cases_unit}", TextFormatUtil.getCasesUnit(totalCasesOpened)))));
            return true;
        }

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(args[0]);
        if (!offlinePlayer.hasPlayedBefore()) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("statistics-command.player-was-never-online", "{player}", args[0])));
            return true;
        }

        plugin.getStorage().loadPlayerData(offlinePlayer.getUniqueId()).thenAccept(playerData -> {
            StringBuilder casesList = new StringBuilder();

            for (Map.Entry<String, Integer> entry : playerData.getCasesMap().entrySet()) {
                casesList.append("<yellow>").append(entry.getValue()).append("x ").append(entry.getKey()).append("<gray>; ");
            }

            sender.sendMessage(MessagesUtil.getComponent("statistics-command.see-statistics-of-player", "{player}", offlinePlayer.getName(),
                    "{gems_amount}", TextFormatUtil.getFormattedGems(playerData.getGems()), "{gems_currency}", TextFormatUtil.getGemsUnit(playerData.getGems()),
                    "{cases_opened}", TextFormatUtil.getFormattedCases(playerData.getCasesOpened()), "{cases_unit}", TextFormatUtil.getCasesUnit(playerData.getCasesOpened()),
                    "{cases_list}", casesList.toString()));
        });
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NotNull
    public List<String> tabComplete(@NotNull CommandSender sender, @NotNull String alias, @NotNull String @NotNull [] args) {
        if (!sender.hasPermission(PERMISSION)) {
            return List.of();
        }

        return args.length == 1 ? Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase())).toList() : List.of();
    }
}