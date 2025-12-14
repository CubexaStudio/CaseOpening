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
package net.cubexa.caseopening.listeners;

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.cases.CaseBlock;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.hooks.BedrockManager;
import net.cubexa.caseopening.inventories.GUIManager;
import net.cubexa.caseopening.manager.CaseBlocksManager;
import net.cubexa.caseopening.manager.CasePurchaseManager;
import net.cubexa.caseopening.utils.PlayerInventoryUtil;
import net.cubexa.caseopening.utils.itemstack.ItemBuilder;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Listens for events related to {@link CaseBlock} instances. <br>
 * Handles player interactions, block placement, block breaking, explosions, pistons, and world changes. <br>
 * Responsible for opening cases, opening case previews, and managing mobile case blocks.
 */
public class CaseBlockListener implements Listener {

    private final CaseOpeningPlugin plugin = CaseOpeningPlugin.getInstance();

    /**
     * Loads all case blocks for the world when a player joins.
     *
     * @param playerJoinEvent The player join event.
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent playerJoinEvent) {
        CaseBlocksManager.loadCaseBlocks(playerJoinEvent.getPlayer().getWorld());
    }

    /**
     * Loads all case blocks for the world when a player changes worlds.
     *
     * @param worldLoadEvent The player changed world event.
     */
    @EventHandler
    public void onPlayerChangedWorldEvent(PlayerChangedWorldEvent worldLoadEvent) {
        CaseBlocksManager.loadCaseBlocks(worldLoadEvent.getPlayer().getWorld());
    }

    /**
     * Handles player interactions with case blocks.
     * Opens the main menu, case previews, or directly opens/buys cases depending on settings.
     *
     * @param playerInteractEvent The player interact event.
     */
    @EventHandler
    public void onCaseBlockInteract(PlayerInteractEvent playerInteractEvent) {
        if (playerInteractEvent.getHand() == null || playerInteractEvent.getHand().equals(EquipmentSlot.OFF_HAND)) {
            return;
        }

        if (playerInteractEvent.getClickedBlock() == null) {
            return;
        }

        CaseBlocksManager.getCaseBlock(playerInteractEvent.getClickedBlock().getLocation()).ifPresent(caseBlock -> {
            if (playerInteractEvent.getAction().isRightClick()) {
                playerInteractEvent.setCancelled(true);
            }
            
            Player player = playerInteractEvent.getPlayer();
            if (!caseBlock.isConnectedWithCase()) {
                if (!playerInteractEvent.getAction().isRightClick()) {
                    return;
                }
                
                if (plugin.isBedrockAddonDisabled()) {
                    GUIManager.openMainMenu(player);
                    return;
                }
                
                BedrockManager.openBedrockFormIfPresent(player, "main-menu", null, false);
                return;
            }

            String caseId = caseBlock.getCaseId();
            Component prefix = MessagesUtil.getComponent("prefix");

            if (playerInteractEvent.getAction().isLeftClick()) {
                if (PlayerInventoryUtil.hasTooFewFreeSlots(player, SettingsConfigValues.CASE_OPENING_NEEDED_FREE_SLOTS)) {
                    player.sendMessage(prefix.append(MessagesUtil.getComponent("open-case.not-enough-space", "{needed_free_slots}", String.valueOf(SettingsConfigValues.CASE_OPENING_NEEDED_FREE_SLOTS))));
                    return;
                }
                
                plugin.getStorage().loadCase(caseId).thenAcceptAsync(crate -> {
                    if (crate == null) {
                        Debug.warn("(CaseBlockListener) Tried to directly open non-existing case: '" + caseId + "'");
                        return;
                    }
                    
                    if (crate.getPermission() != null && !player.hasPermission(crate.getPermission())) {
                        player.sendMessage(prefix.append(MessagesUtil.getComponent("open-case.no-permission")));
                        return;
                    }
                    
                    plugin.getStorage().loadPlayerData(player.getUniqueId()).thenAcceptAsync(playerData -> {
                        if (playerData.getCases(caseId) >= 1) {
                            crate.open(player, playerData, false);
                        } else if (SettingsConfigValues.DIRECTLY_BUY_CASE_ENABLED) {
                            if (SettingsConfigValues.DIRECTLY_BUY_CASE_WITH_CONFIRM_MENU) {
                                if (plugin.isBedrockAddonDisabled()) {
                                    GUIManager.openConfirmCaseBuyMenu(player, crate, true);
                                    return;
                                }
                                
                                BedrockManager.openBedrockFormIfPresent(player, "confirm-case-buy-menu", crate, true);
                            } else {
                                CasePurchaseManager.handleDirectCasePurchase(player, crate.getCaseId(), crate.getPrice(), true, prefix);
                            }
                        } else {
                            player.sendMessage(prefix.append(MessagesUtil.getComponent("open-case.no-cases")));
                        }
                    }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
                }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
            } else {
                Bukkit.getLogger().info("playerInteractEvent fired: right click on direct case block");
                plugin.getStorage().loadCase(caseId).thenAcceptAsync(crate -> {
                    if (crate == null) {
                        Debug.warn("(CaseBlockListener) Tried to directly open non-existing case preview: '" + caseId + "'");
                        return;
                    }
                    
                    if (crate.getPermission() != null && !player.hasPermission(crate.getPermission())) {
                        player.sendMessage(prefix.append(MessagesUtil.getComponent("case-preview.no-permission")));
                        return;
                    }
                    
                    if (GUIManager.getMaxPage(crate) < 0) {
                        Bukkit.getLogger().info("playerInteractEvent fired: no rewards");
                        player.sendMessage(prefix.append(MessagesUtil.getComponent("case-preview.no-rewards")));
                        return;
                    }
                    
                    GUIManager.openCasePreviewMenu(player, crate, 0, true);
                }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
            }
        });
    }

    /**
     * Handles placement of mobile case blocks.
     * Validates whether mobile blocks are allowed, creates case blocks, and sets the correct material and facing.
     *
     * @param blockPlaceEvent The block place event.
     */
    @EventHandler
    public void onCaseBlockPlace(BlockPlaceEvent blockPlaceEvent) {
        ItemMeta itemMeta = blockPlaceEvent.getItemInHand().getItemMeta();
        if (itemMeta == null) {
            return;
        }

        PersistentDataContainer persistentDataContainer = itemMeta.getPersistentDataContainer();
        if (!persistentDataContainer.has(plugin.getNamespacedKey(), PersistentDataType.STRING)) {
            return;
        }
        
        if (!Objects.requireNonNull(persistentDataContainer.get(plugin.getNamespacedKey(), PersistentDataType.STRING)).equalsIgnoreCase("mobile-case-block")) {
            return;
        }

        if (!SettingsConfigValues.CASE_BLOCKS_MOBILE_ENABLED) {
            blockPlaceEvent.setCancelled(true);
            return;
        }

        Player player = blockPlaceEvent.getPlayer();
        Block block = blockPlaceEvent.getBlock();
        Location blockLocation = block.getLocation();
        List<String> mobileCaseBlockHologram = SettingsConfigValues.CASE_BLOCKS_MOBILE_BLOCK_HOLOGRAM.stream().map(line -> line.replace("{player}", player.getName())).toList();

        CaseBlocksManager.addCaseBlock(new CaseBlock(blockLocation, null, true, player.getUniqueId(), !SettingsConfigValues.CASE_BLOCKS_MOBILE_BLOCK_HOLOGRAM.isEmpty(), mobileCaseBlockHologram, false, null));

        if (SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_MATERIAL.equalsIgnoreCase(SettingsConfigValues.CASE_BLOCKS_MOBILE_BLOCK_MATERIAL)) {
            return;
        }
        
        Material material = getMaterialOrBarrier(SettingsConfigValues.CASE_BLOCKS_MOBILE_BLOCK_MATERIAL.toUpperCase());
        BlockData oldBlockData = block.getBlockData();
        if (oldBlockData instanceof Directional oldDirectional) {
            BlockData newBlockData = material.createBlockData();
            if (newBlockData instanceof Directional newDirectional) {
                newDirectional.setFacing(oldDirectional.getFacing());
                block.setType(material);
                block.setBlockData(newBlockData);
            }
        }
    }

    /**
     * Prevents breaking of solid case blocks.
     *
     * @param blockBreakEvent The block break event.
     */
    @EventHandler
    public void onCaseBlockBreak(BlockBreakEvent blockBreakEvent) {
        CaseBlocksManager.getCaseBlock(blockBreakEvent.getBlock().getLocation()).ifPresent(caseBlock -> {
            if (caseBlock.isSolidCaseBlock()) {
                blockBreakEvent.setCancelled(true);
            }
        });
    }

    /**
     * Handles block drop items for mobile case blocks.
     * Removes the original block drops and drops the configured mobile item with display name, lore, and optional glowing.
     *
     * @param blockDropItemEvent The block drop item event.
     */
    @EventHandler
    public void onBlockDropItem(BlockDropItemEvent blockDropItemEvent) {
        Location blockLocation = blockDropItemEvent.getBlock().getLocation();
        CaseBlocksManager.getCaseBlock(blockLocation).ifPresent(caseBlock -> {
            CaseBlocksManager.removeCaseBlock(caseBlock);
            if (!caseBlock.isSolidCaseBlock()) {
                blockDropItemEvent.getItems().clear();

                Material material = getMaterialOrBarrier(SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_MATERIAL.toUpperCase());
                ItemBuilder itemBuilder = new ItemBuilder(material, 1).setDisplayName(MiniMessage.miniMessage().deserialize(SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_DISPLAY_NAME).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE));
                itemBuilder.setLore(SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_LORE.stream().map(line -> MiniMessage.miniMessage().deserialize(line).decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE)).toList());
                if (SettingsConfigValues.CASE_BLOCKS_MOBILE_ITEM_GLOWING) {
                    itemBuilder.setGlowing();
                }

                World world = blockLocation.getWorld();
                if (world == null) {
                    Debug.warn("(CaseBlockListener) The world of a BlockDropItemEvent is somehow null");
                    return;
                }

                world.dropItem(blockLocation, itemBuilder.setSecret("mobile-case-block").build());
            }
        });
    }

    /**
     * Prevents pistons from moving case blocks when extending.
     *
     * @param blockPistonExtendEvent The piston extend event.
     */
    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent blockPistonExtendEvent) {
        blockPistonExtendEvent.setCancelled(onCaseBlockMove(blockPistonExtendEvent.getBlocks()));
    }

    /**
     * Prevents pistons from moving case blocks when retracting.
     *
     * @param blockPistonRetractEvent The piston retract event.
     */
    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent blockPistonRetractEvent) {
        blockPistonRetractEvent.setCancelled(onCaseBlockMove(blockPistonRetractEvent.getBlocks()));
    }

    /**
     * Cancels explosions that would affect case blocks from entities.
     *
     * @param entityExplodeEvent The entity explode event.
     */
    @EventHandler
    public void onEntityExplosion(EntityExplodeEvent entityExplodeEvent) {
        entityExplodeEvent.setCancelled(onCaseBlockExplosion(entityExplodeEvent.blockList()));
    }

    /**
     * Cancels explosions that would affect case blocks from blocks.
     *
     * @param blockExplodeEvent The block explode event.
     */
    @EventHandler
    public void onBlockExplosion(BlockExplodeEvent blockExplodeEvent) {
        blockExplodeEvent.setCancelled(onCaseBlockExplosion(blockExplodeEvent.blockList()));
    }

    /**
     * Checks if any block in the list is a case block to prevent movement.
     *
     * @param blockList The list of blocks being moved.
     * @return {@code true} if a case block is present in the list; {@code false} otherwise.
     */
    private boolean onCaseBlockMove(List<Block> blockList) {
        return blockList.stream().anyMatch(block -> CaseBlocksManager.getCaseBlock(block.getLocation()).isPresent());
    }

    /**
     * Checks if any block in the list is a case block to prevent explosions.
     *
     * @param blockList The list of blocks affected by an explosion.
     * @return {@code true} if a case block is present in the list; {@code false} otherwise.
     */
    private boolean onCaseBlockExplosion(List<Block> blockList) {
        return blockList.stream().anyMatch(block -> CaseBlocksManager.getCaseBlock(block.getLocation()).isPresent());
    }

    /**
     * Returns the {@link Material} by name, or {@link Material}{@code #BARRIER} if the name is invalid.
     *
     * @param name The name of the material.
     * @return The resolved {@link Material}.
     */
    private Material getMaterialOrBarrier(String name) {
        return Optional.ofNullable(Material.getMaterial(name.toUpperCase())).orElse(Material.BARRIER);
    }
}