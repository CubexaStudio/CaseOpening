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
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.cases.rewards.types.*;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.listeners.CaseBlockSetupChatListener;
import net.cubexa.caseopening.listeners.CaseSetupChatListener;
import net.cubexa.caseopening.manager.CaseBlocksManager;
import net.cubexa.caseopening.utils.DurationParser;
import net.cubexa.caseopening.utils.PlayerInventoryUtil;
import net.cubexa.caseopening.utils.ValueChecker;
import net.cubexa.caseopening.utils.itemstack.ItemBuilder;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * Represents the case command of the {@link CaseOpeningPlugin}.
 * <p>
 * Allows admins to manage cases, case rewards and case blocks. Furthermore,
 * the command allows admins to give players mobile case blocks and cases.
 */
public class CaseCommand extends Command {

    public static List<String> caseIds;

    private final CaseOpeningPlugin plugin;
    private final String PERMISSION;

    /**
     * Creates a new {@link CaseCommand} and sets aliases, description, usage, and permission.
     */
    public CaseCommand() {
        super(SettingsConfigValues.COMMAND_CASE_NAMES.get(0));
        this.plugin = CaseOpeningPlugin.getInstance();
        List<String> commandNames = new ArrayList<>(SettingsConfigValues.COMMAND_CASE_NAMES);
        commandNames.remove(0);
        setAliases(commandNames);
        setDescription(SettingsConfigValues.COMMAND_CASE_DESCRIPTION);
        setUsage(SettingsConfigValues.COMMAND_CASE_USAGE);
        this.PERMISSION = SettingsConfigValues.COMMAND_CASE_PERMISSION;
        plugin.getStorage().loadAllCaseIds().thenAccept(caseIdList -> caseIds = caseIdList);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        Component prefix = MessagesUtil.getComponent("prefix");
        if (!(sender instanceof Player player)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("no-player")));
            return true;
        }

        if (!player.hasPermission(PERMISSION)) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("no-permission", "{perm}", PERMISSION)));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create" -> handleCreateCase(player, args, prefix);
            case "delete" -> handleDeleteCase(player, args, prefix);
            case "add-block" -> handleAddCaseBlock(player, args, prefix);
            case "remove-block" -> handleRemoveCaseBlock(player, prefix);
            case "add-reward" -> handleAddCaseReward(player, args, prefix);
            case "remove-reward" -> handleRemoveCaseReward(player, args, prefix);
            case "give-cases" -> handleGiveCases(player, args, prefix);
            case "remove-cases" -> handleRemoveCases(player, args, prefix);
            case "give-mobile" -> handleGiveMobileCaseBlock(player, args, prefix);
            default -> player.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
        }

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NotNull
    public List<String> tabComplete(@NotNull CommandSender sender, @NotNull String alias, @NotNull String @NotNull[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            return List.of();
        }

        if (args.length == 1) {
            return Stream.of("create", "delete", "add-reward", "remove-reward", "add-block", "remove-block", "give-cases", "remove-cases", "give-mobile").filter(subCommand -> subCommand.startsWith(args[0].toLowerCase())).toList();
        }

        String subCommand = args[0].toLowerCase();
        switch (args.length) {
            case 2 -> {
                return switch (subCommand) {
                    case "add-block" -> List.of("WITH-PARTICLES");
                    case "create" -> List.of("ID");
                    case "delete", "add-reward", "remove-reward" -> caseIds.stream().filter(caseId -> caseId.toLowerCase().startsWith(args[1].toLowerCase())).toList();
                    case "give-cases", "remove-cases", "give-mobile" -> Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase())).toList();
                    default -> List.of();
                };
            }

            case 3 -> {
                return switch (subCommand) {
                    case "add-block" -> Arrays.stream(Particle.values()).map(Enum::name).filter(name -> name.startsWith(args[2].toUpperCase())).toList();
                    case "create" -> List.of("PRICE");
                    case "add-reward" -> Stream.of("ITEM", "GEMS", "MONEY", "COMMAND", "PERMISSION").filter(rewardType -> rewardType.startsWith(args[2].toUpperCase())).toList();
                    case "remove-reward" -> List.of("INDEX");
                    case "give-cases", "remove-cases" -> caseIds.stream().filter(caseId -> caseId.toLowerCase().startsWith(args[2].toLowerCase())).toList();
                    default -> List.of();
                };
            }

            case 4 -> {
                return switch (subCommand) {
                    case "add-block" -> List.of("WITH-HOLOGRAM");
                    case "create" -> List.of("GLOWING");
                    case "add-reward" -> List.of("CHANCE");
                    case "give-cases", "remove-cases" -> List.of("AMOUNT");
                    default -> List.of();
                };
            }

            case 5 -> {
                if (!subCommand.equals("add-reward")) {
                    return switch (subCommand) {
                        case "add-block" -> List.of("HOLOGRAM-CONTENT");
                        case "create" -> List.of("DISPLAY-NAME");
                        default -> List.of();
                    };
                }

                return switch (args[2].toUpperCase()) {
                    case "ITEM", "COMMAND" -> List.of("IS-LIMITED");
                    case "GEMS" -> List.of("AMOUNT-OF-GEMS");
                    case "MONEY" -> List.of("AMOUNT-OF-MONEY");
                    case "PERMISSION" -> List.of("PERMISSION");
                    default -> List.of();
                };
            }

            case 6 -> {
                if (!subCommand.equals("add-reward")) return List.of();
                return switch (args[2].toUpperCase()) {
                    case "ITEM", "COMMAND" -> List.of("MAX-AVAILABLE");
                    case "PERMISSION" -> List.of("DURATION");
                    default -> List.of("IS-LIMITED");
                };
            }

            case 7 -> {
                if (!subCommand.equals("add-reward")) return List.of();
                return switch (args[2].toUpperCase()) {
                    case "ITEM", "COMMAND" -> List.of("WITH-BROADCAST-MESSAGE");
                    case "PERMISSION" -> List.of("IS-LIMITED");
                    default -> List.of("MAX-AVAILABLE");
                };
            }

            case 8 -> {
                if (!subCommand.equals("add-reward")) return List.of();
                return switch (args[2].toUpperCase()) {
                    case "COMMAND" -> List.of("COMMAND");
                    case "PERMISSION" -> List.of("MAX-AVAILABLE");
                    default -> List.of();
                };
            }

            case 9 -> {
                if (subCommand.equals("add-reward") && args[2].equalsIgnoreCase("PERMISSION")) {
                    return List.of("WITH-BROADCAST-MESSAGE");
                }
            }
        }

        return List.of();
    }

    /**
     * Handles the {@code create} sub-command to create a case.
     *
     * @param player The {@link Player} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleCreateCase(Player player, String[] args, Component prefix) {
        if (args.length < 5) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return;
        }

        String caseId = args[1];
        if (caseId.length() > 16) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.create.case-id-too-long")));
            return;
        }

        plugin.getStorage().loadCase(caseId).thenAccept(crate -> {
            if (crate != null) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.create.already-case-with-id", "{case_id}", caseId)));
                return;
            }

            if (!ValueChecker.isValidInt(args[2], true)) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.create.invalid-price", "{input}", args[2])));
                return;
            }

            ItemStack itemStack = player.getInventory().getItemInMainHand();
            if (itemStack.getType().equals(Material.AIR)) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.create.no-item-in-mainhand")));
                return;
            }

            if (ValueChecker.isInvalidBoolean(args[3])) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.create.invalid-glowing-boolean", "{input}", args[3])));
                return;
            }

            String displayName = combineArgsFromIndex(args, 4);
            if (displayName.length() > 128) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.create.display-name-too-long")));
                return;
            }

            CaseSetupChatListener.CaseSetupSession caseSetupSession = new CaseSetupChatListener.CaseSetupSession(caseId, displayName, itemStack, Boolean.parseBoolean(args[3]), Integer.parseInt(args[2]));
            CaseSetupChatListener.setupSessions.put(player, caseSetupSession);

            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.create.permission-message")));

            Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, ()-> {
                CaseSetupChatListener.CaseSetupSession storedCaseSetupSession = CaseSetupChatListener.setupSessions.get(player);

                if (storedCaseSetupSession != null && storedCaseSetupSession == caseSetupSession) {
                    CaseSetupChatListener.setupSessions.remove(player);
                }
            }, 600L);
        });
    }

    /**
     * Handles the {@code delete} sub-command to delete a case.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleDeleteCase(CommandSender sender, String[] args, Component prefix) {
        if (args.length < 2) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return;
        }

        String caseId = args[1];
        plugin.getStorage().loadCase(caseId).thenAccept(crate -> {
            if (crate == null) {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.delete.no-case-with-id", "{case_id}", caseId)));
                return;
            }

            plugin.getStorage().deleteCase(caseId).thenAccept(unused -> {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.delete.success", "{case_id}", caseId)));

                plugin.getStorage().loadAllCaseIds().thenAccept(caseIdList -> caseIds = caseIdList);
            });
        });
    }

    /**
     * Handles the {@code add-block} sub-command to add a case block.
     *
     * @param player The {@link Player} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleAddCaseBlock(Player player, String[] args, Component prefix) {
        if (args.length < 5) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return;
        }

        Block targetBlock = player.getTargetBlockExact(5);
        if (targetBlock == null) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-block.no-target-block")));
            return;
        }

        if (CaseBlocksManager.getCaseBlock(targetBlock.getLocation()).isPresent()) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-block.already-case-block")));
            return;
        }

        if (ValueChecker.isInvalidBoolean(args[1])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-block.invalid-boolean", "{input}", args[1])));
            return;
        }

        boolean withParticles = Boolean.parseBoolean(args[1]);
        try {
            Particle particles = Particle.valueOf(args[2].toUpperCase());
            if (ValueChecker.isInvalidBoolean(args[3])) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-block.invalid-boolean", "{input}", args[3])));
                return;
            }

            String hologram = combineArgsFromIndex(args, 4);

            hologram = hologram.replace("\\n", "\n");

            List<String> finalHologram = Arrays.stream(hologram.split("\n"))
                    .map(line -> {
                        if (line.contains("&")) {
                            return MiniMessage.miniMessage().serialize(CaseOpeningPlugin.getInstance().getLegacyComponentSerializer().deserialize(line));
                        }
                        return line;
                    }).toList();

            CaseBlockSetupChatListener.CaseBlockSetupSession caseBlockSetupSession = new CaseBlockSetupChatListener.CaseBlockSetupSession(targetBlock, Boolean.parseBoolean(args[3]), finalHologram, withParticles, particles);
            CaseBlockSetupChatListener.setupSessions.put(player, caseBlockSetupSession);

            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-block.type-message")));

            Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, ()-> {
                CaseBlockSetupChatListener.CaseBlockSetupSession storedCaseBlockSetupSession = CaseBlockSetupChatListener.setupSessions.get(player);

                if (storedCaseBlockSetupSession != null && storedCaseBlockSetupSession == caseBlockSetupSession) {
                    CaseBlockSetupChatListener.setupSessions.remove(player);
                }
            }, 600L);
        } catch (IllegalArgumentException ignored) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-block.invalid-particle", "{input}", args[2])));
        }
    }

    /**
     * Handles the {@code remove-block} sub-command to remove a case block.
     *
     * @param player The {@link Player} executing the command.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleRemoveCaseBlock(Player player, Component prefix) {
        Block targetBlock = player.getTargetBlockExact(5);
        if (targetBlock == null) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-block.no-target-block")));
            return;
        }

        CaseBlocksManager.getCaseBlock(targetBlock.getLocation()).ifPresentOrElse(caseBlock -> {
            CaseBlocksManager.removeCaseBlock(caseBlock);

            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-block.success")));
        }, () -> player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-block.no-case-block"))));
    }

    /**
     * Handles the {@code remove-reward} sub-command to remove a case reward.
     *
     * @param player The {@link Player} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleRemoveCaseReward(Player player, String[] args, Component prefix) {
        if (args.length != 3) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return;
        }

        String caseId = args[1];
        plugin.getStorage().loadCase(caseId).thenAccept(crate -> {
            if (crate == null) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-reward.case-does-not-exist", "{input}", caseId)));
                return;
            }

            if (!ValueChecker.isValidInt(args[2], true)) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-reward.invalid-index", "{input}", args[2])));
                return;
            }

            int index = Integer.parseInt(args[2]) - 1;
            if (index < 0 || index >= crate.getRewards().size()) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-reward.reward-does-not-exist", "{input}", args[2])));
                return;
            }

            crate.removeCaseReward(index);

            plugin.getStorage().saveCase(crate).thenAccept(unused -> player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-reward.success"))));
        });
    }

    /**
     * Handles the {@code give-cases} sub-command to give a player cases.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleGiveCases(CommandSender sender, String[] args, Component prefix) {
        if (args.length != 4) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return;
        }

        if (!ValueChecker.isValidInt(args[3], true)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.give-cases.invalid-amount", "{input}", args[3])));
            return;
        }

        OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(args[1]);
        if (!targetPlayer.hasPlayedBefore() && !targetPlayer.isOnline()) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.give-cases.player-never-online", "{player}", args[1])));
            return;
        }

        plugin.getStorage().loadPlayerData(targetPlayer.getUniqueId()).thenAccept(playerData -> {
            int amount = Integer.parseInt(args[3]);

            if (playerData.getCases(args[2]) + amount < 0) {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.give-cases.would-reach-over-maximum", "{player}", targetPlayer.getName())));
                return;
            }

            playerData.addCases(args[2], amount);

            plugin.getStorage().savePlayerData(playerData).thenAccept(unused -> sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.give-cases.success", "{player}", targetPlayer.getName(), "{amount}", args[3], "{case_id}", args[2]))));
        });
    }

    /**
     * Handles the {@code remove-cases} sub-command to remove cases from a player.
     *
     * @param sender The {@link Player} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleRemoveCases(CommandSender sender, String[] args, Component prefix) {
        if (args.length != 4) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return;
        }

        if (!ValueChecker.isValidInt(args[3], true)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-cases.invalid-amount", "{input}", args[3])));
            return;
        }

        OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(args[1]);
        if (!targetPlayer.hasPlayedBefore() && !targetPlayer.isOnline()) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-cases.player-never-online", "{player}", args[1])));
            return;
        }

        plugin.getStorage().loadPlayerData(targetPlayer.getUniqueId()).thenAccept(playerData -> {
            int amount = Integer.parseInt(args[3]);

            if (playerData.getCases(args[2]) - amount < 0) {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-cases.would-drop-into-negative", "{player}", targetPlayer.getName())));
                return;
            }

            playerData.removeCases(args[2], amount);

            plugin.getStorage().savePlayerData(playerData).thenAccept(unused -> {
                sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.remove-cases.success", "{player}", targetPlayer.getName(), "{amount}", args[3], "{case_id}", args[2])));
            });
        });
    }

    /**
     * Handles the {@code give-mobile} sub-command to give a player a mobile case block.
     *
     * @param sender The {@link CommandSender} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleGiveMobileCaseBlock(CommandSender sender, String[] args, Component prefix) {
        if (args.length != 2) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("wrong-usage", "{usage}", getUsage())));
            return;
        }

        Player targetPlayer = Bukkit.getPlayerExact(args[1]);
        if (targetPlayer == null || !targetPlayer.isOnline()) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.give-mobile.player-not-online", "{input}", args[1])));
            return;
        }

        if (PlayerInventoryUtil.hasTooFewFreeSlots(targetPlayer, 1)) {
            sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.give-mobile.player-has-not-enough-space", "{player}", args[1])));
            return;
        }

        Material material = Material.getMaterial(SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_MATERIAL.toUpperCase());
        if (material == null) {
            material = Material.BARRIER;
        }

        ItemBuilder itemBuilder = new ItemBuilder(material, 1);

        itemBuilder.setDisplayName(MiniMessage.miniMessage().deserialize(SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_DISPLAY_NAME).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        itemBuilder.setLore(SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_LORE.stream().map(line -> MiniMessage.miniMessage().deserialize(line).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE)).toList());

        itemBuilder.setSecret("mobile-case-block").build();

        if (SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_GLOWING) {
            itemBuilder.setGlowing();
        }

        targetPlayer.getInventory().addItem(itemBuilder.build());

        sender.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.give-mobile.success", "{player}", args[1])));
    }

    /**
     * Handles the {@code add-reward} sub-command to add a case reward.
     *
     * @param player The {@link Player} executing the command.
     * @param args The command arguments.
     * @param prefix The prefix {@link Component} used for messages.
     */
    private void handleAddCaseReward(Player player, String[] args, Component prefix) {
        String type = args.length >= 3 ? args[2].toUpperCase() : "ITEM";

        int requiredArgs = switch (type) {
            case "GEMS", "MONEY", "COMMAND" -> 8;
            case "PERMISSION" -> 9;
            default -> 7;
        };

        if (args.length < requiredArgs) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.too-few-arguments", "{required_arguments}", String.valueOf(requiredArgs))));
            return;
        }

        plugin.getStorage().loadCase(args[1]).thenAccept(crate -> {
            if (crate == null) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.case-does-not-exist", "{input}", args[1])));
                return;
            }

            ItemStack item = player.getInventory().getItemInMainHand();
            if (item.getType() == Material.AIR) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.no-item-in-mainhand")));
                return;
            }

            if (!ValueChecker.isValidDouble(args[3], true)) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-chance", "{input}", args[3])));
                return;
            }

            double chance = Double.parseDouble(args[3]);

            boolean shouldSaveCase = switch (type) {
                case "ITEM" -> handleAddItemReward(crate, player, args, chance, item, prefix);
                case "GEMS", "MONEY" -> handleAddGemsOrMoneyReward(crate, player, args, chance, item, type, prefix);
                case "COMMAND" -> handleAddCommandReward(crate, player, args, chance, item, prefix);
                case "PERMISSION" -> handleAddPermissionReward(crate, player, args, chance, item, prefix);
                default -> {
                    player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-reward-type", "{input}", type)));
                    yield false;
                }
            };

            if (!shouldSaveCase) {
                return;
            }

            plugin.getStorage().saveCase(crate).thenAccept(unused -> player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.success"))));
        });
    }

    /**
     * Handles adding an {@link ItemCaseReward} to the given {@link CaseImpl}.
     * <p>
     * Validates the input arguments for boolean and integer values, 
     * and sends error messages to the {@link Player} if invalid.
     *
     * @param crate The {@link CaseImpl} to which the reward will be added.
     * @param player The {@link Player} who executes the command.
     * @param args The command arguments used to define the reward.
     * @param chance The chance of receiving the reward.
     * @param item The {@link ItemStack} associated with the reward.
     * @param prefix The {@link Component} used as a message prefix.
     * @return {@code true} if the reward was successfully added; {@code false} otherwise.
     */
    private boolean handleAddItemReward(CaseImpl crate, Player player, String[] args, double chance, ItemStack item, Component prefix) {
        if (ValueChecker.isInvalidBoolean(args[4])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-boolean", "{input}", args[4])));
            return false;
        }

        if (!ValueChecker.isValidInt(args[5], true)) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-number", "{input}", args[5])));
            return false;
        }

        if (ValueChecker.isInvalidBoolean(args[6])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-boolean", "{input}", args[6])));
            return false;
        }

        boolean isLimited = Boolean.parseBoolean(args[4]);
        int maxAvailable = isLimited ? Integer.parseInt(args[5]) : -1;
        boolean broadcast = Boolean.parseBoolean(args[6]);

        crate.addCaseReward(new ItemCaseReward(chance, item, broadcast, isLimited, maxAvailable, maxAvailable));
        return true;
    }

    /**
     * Handles adding either a {@link GemsCaseReward} or a {@link MoneyCaseReward}
     * to the given {@link CaseImpl}.
     * <p>
     * Validates numerical and boolean arguments
     * and sends error messages to the {@link Player} if invalid.
     *
     * @param crate The {@link CaseImpl} to which the reward will be added.
     * @param player The {@link Player} who executes the command.
     * @param args The command arguments used to define the reward.
     * @param chance The chance of receiving the reward.
     * @param item The {@link ItemStack} associated with the reward.
     * @param type The type of reward, either {@code GEMS} or {@code MONEY}.
     * @param prefix The {@link Component} used as a message prefix.
     * @return {@code true} if the reward was successfully added; {@code false} otherwise.
     */
    private boolean handleAddGemsOrMoneyReward(CaseImpl crate, Player player, String[] args, double chance, ItemStack item, String type, Component prefix) {
        boolean isValidAmount = type.equals("GEMS") ? ValueChecker.isValidInt(args[4], true) : ValueChecker.isValidDouble(args[4], true);

        if (!isValidAmount) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-number", "{input}", args[4])));
            return false;
        }

        if (ValueChecker.isInvalidBoolean(args[5])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-boolean", "{input}", args[5])));
            return false;
        }

        if (!ValueChecker.isValidInt(args[6], true)) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-number", "{input}", args[6])));
            return false;
        }

        if (ValueChecker.isInvalidBoolean(args[7])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-boolean", "{input}", args[7])));
            return false;
        }

        boolean isLimited = Boolean.parseBoolean(args[5]);
        int maxAvailable = isLimited ? Integer.parseInt(args[6]) : 0;
        boolean broadcast = Boolean.parseBoolean(args[7]);

        if (type.equals("GEMS")) {
            int gemsAmount = Integer.parseInt(args[4]);
            crate.addCaseReward(new GemsCaseReward(chance, item, broadcast, isLimited, maxAvailable, maxAvailable, gemsAmount));
        } else {
            double moneyAmount = Double.parseDouble(args[4]);
            crate.addCaseReward(new MoneyCaseReward(chance, item, broadcast, isLimited, maxAvailable, maxAvailable, moneyAmount));
        }

        return true;
    }

    /**
     * Handles adding a {@link CommandCaseReward} to the given {@link CaseImpl}.
     * <p>
     * Validates boolean and integer arguments, extracts the command from the input,
     * and sends error messages to the {@link Player} if invalid.
     *
     * @param crate The {@link CaseImpl} to which the reward will be added.
     * @param player The {@link Player} who executes the command.
     * @param args The command arguments used to define the reward.
     * @param chance The chance of receiving the reward.
     * @param item The {@link ItemStack} associated with the reward.
     * @param prefix The {@link Component} used as a message prefix.
     * @return {@code true} if the reward was successfully added; {@code false} otherwise.
     */
    private boolean handleAddCommandReward(CaseImpl crate, Player player, String[] args, double chance, ItemStack item, Component prefix) {
        if (ValueChecker.isInvalidBoolean(args[4])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-boolean", "{input}", args[4])));
            return false;
        }

        if (!ValueChecker.isValidInt(args[5], true)) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-number", "{input}", args[5])));
            return false;
        }

        if (ValueChecker.isInvalidBoolean(args[6])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-boolean", "{input}", args[6])));
            return false;
        }

        boolean isLimited = Boolean.parseBoolean(args[4]);
        int maxAvailable = isLimited ? Integer.parseInt(args[5]) : 0;
        boolean broadcast = Boolean.parseBoolean(args[6]);

        String command = combineArgsFromIndex(args, 7);
        if (command.length() > 255) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.command-too-long")));
            return false;
        }

        crate.addCaseReward(new CommandCaseReward(chance, item, broadcast, isLimited, maxAvailable, maxAvailable, command));
        return true;
    }

    /**
     * Handles adding a {@link PermissionCaseReward} to the given {@link CaseImpl}.
     * <p>
     * Validates boolean, integer, and duration arguments, and sends error messages
     * to the {@link Player} if invalid.
     *
     * @param crate The {@link CaseImpl} to which the reward will be added.
     * @param player The {@link Player} who executes the command.
     * @param args The command arguments used to define the reward.
     * @param chance The chance of receiving the reward.
     * @param item The {@link ItemStack} associated with the reward.
     * @param prefix The {@link Component} used as a message prefix.
     * @return {@code true} if the reward was successfully added; {@code false} otherwise.
     */
    private boolean handleAddPermissionReward(CaseImpl crate, Player player, String[] args, double chance, ItemStack item, Component prefix) {
        String permission = args[4];
        if (permission.length() > 255) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.permission-too-long")));
            return false;
        }

        if (ValueChecker.isInvalidBoolean(args[6])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-boolean", "{input}", args[6])));
            return false;
        }

        if (!ValueChecker.isValidInt(args[7], true)) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-number", "{input}", args[7])));
            return false;
        }

        if (ValueChecker.isInvalidBoolean(args[8])) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-boolean", "{input}", args[8])));
            return false;
        }

        DurationParser.ParsedDuration parsedDuration = DurationParser.parse(args[5]);
        if (parsedDuration == null) {
            player.sendMessage(prefix.append(MessagesUtil.getComponent("case-command.add-reward.invalid-permission-duration", "{input}", args[5])));
            return false;
        }

        boolean isLimited = Boolean.parseBoolean(args[6]);
        int maxAvailable = isLimited ? Integer.parseInt(args[7]) : 0;
        boolean broadcast = Boolean.parseBoolean(args[8]);

        crate.addCaseReward(new PermissionCaseReward(chance, item, broadcast, isLimited, maxAvailable, maxAvailable, permission, parsedDuration.amount(), parsedDuration.unit()));
        return true;
    }

    /**
     * Combines arguments from the given start index into a single string,
     * separated by spaces. Used for commands that consist of multiple words.
     *
     * @param args The command arguments.
     * @param startIndex The index at which to start combining.
     * @return The combined string, or an empty string if {@code args.length} is smaller than the {@code startIndex}.
     */
    private String combineArgsFromIndex(String[] args, int startIndex) {
        if (args.length <= startIndex) return "";
        return String.join(" ", Arrays.asList(args).subList(startIndex, args.length));
    }
}