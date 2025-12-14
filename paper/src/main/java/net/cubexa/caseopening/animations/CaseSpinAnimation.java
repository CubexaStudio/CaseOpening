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
package net.cubexa.caseopening.animations;

import net.cubexa.caseapi.events.FailedCaseOpenEvent;
import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.cases.rewards.CaseRewardImpl;
import net.cubexa.caseopening.configs.objects.MenuItem;
import net.cubexa.caseopening.configs.values.MenuConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.inventories.CustomInventoryHolder;
import net.cubexa.caseopening.utils.itemstack.ItemBuilder;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

/**
 * Represents a spinning animation for opening a {@link CaseImpl} and revealing the pre-calculated won {@link CaseRewardImpl}.
 */
public class CaseSpinAnimation {

    public static final Map<Player, List<CaseSpinAnimation>> caseSpinAnimations = new ConcurrentHashMap<>();

    private final CaseOpeningPlugin plugin;

    private final Player player;
    private final CaseImpl crate;
    private final CaseRewardImpl winningCaseReward;
    private volatile boolean skipAnimation;

    /**
     * Creates a new {@code CaseSpinAnimation} for the given player and crate.
     *
     * @param player The player who will see the animation.
     * @param crate The crate being opened.
     * @param winningCaseReward The reward the player will win.
     */
    public CaseSpinAnimation(Player player, CaseImpl crate, CaseRewardImpl winningCaseReward) {
        this.plugin = CaseOpeningPlugin.getInstance();
        this.player = player;
        this.crate = crate;
        this.winningCaseReward = winningCaseReward;
        this.skipAnimation = false;
        caseSpinAnimations.computeIfAbsent(player, p -> Collections.synchronizedList(new ArrayList<>())).add(this);
    }

    /**
     * Skips the animation and immediately reveals the winning reward.
     */
    public void skip() {
        skipAnimation = true;
    }

    /**
     * Starts the spinning animation and executes a consumer when finished.
     *
     * @param availableCaseRewards The list of available {@link CaseRewardImpl}.
     * @param whenFinishedConsumer The consumer to execute after the animation finishes.
     */
    public void start(List<CaseRewardImpl> availableCaseRewards, Consumer<Void> whenFinishedConsumer) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                int minIterations = (int) (MenuConfigValues.CASE_SPIN_MENU_SPIN_DURATION_MIN_TICKS / 4);
                int maxIterations = (int) (MenuConfigValues.CASE_SPIN_MENU_SPIN_DURATION_MAX_TICKS / 4);
                int targetPosition = minIterations + ThreadLocalRandom.current().nextInt(maxIterations - minIterations + 1);

                double[] cumulative = new double[availableCaseRewards.size()];
                double sum = 0;
                for (int i = 0; i < availableCaseRewards.size(); i++) {
                    sum += availableCaseRewards.get(i).getChance();
                    cumulative[i] = sum;
                }

                List<ItemStack> spinningItems = new ArrayList<>(targetPosition + 9);
                for (int i = 0; i < targetPosition + 9; i++) {
                    if (i == targetPosition + 4) {
                        spinningItems.add(winningCaseReward.getItemStack());
                        continue;
                    }

                    int index = Arrays.binarySearch(cumulative, ThreadLocalRandom.current().nextDouble(sum));
                    if (index < 0) {
                        index = -index - 1;
                    }
                    if (index >= availableCaseRewards.size()) {
                        index = availableCaseRewards.size() - 1;
                    }

                    spinningItems.add(availableCaseRewards.get(index).getItemStack());
                }

                Bukkit.getScheduler().runTask(plugin, () -> {
                    try {
                        Inventory inventory = Bukkit.createInventory(new CustomInventoryHolder("case-spin:" + crate.getCaseId()), MenuConfigValues.CASE_SPIN_MENU_SIZE, MiniMessage.miniMessage().deserialize(MenuConfigValues.CASE_SPIN_MENU_TITLE.replace("{case_name}", crate.getDisplayName())));

                        if (MenuConfigValues.CASE_SPIN_MENU_GLASS_ENABLED) {
                            for (int i = 0; i < inventory.getSize(); i++) {
                                inventory.setItem(i, ItemBuilder.getGlassById(MenuConfigValues.CASE_SPIN_MENU_GLASS_ID));
                            }
                        }

                        for (MenuItem menuItem : MenuConfigValues.CASE_SPIN_MENU_ITEMS) {
                            if (menuItem.hasRequiredPermission(player)) {
                                if (!menuItem.doesOnlyAppearAfterFinish()) {
                                    ItemStack itemStack = menuItem.getItemStack();
                                    for (int slot : menuItem.getSlots()) {
                                        inventory.setItem(slot, itemStack);
                                    }
                                }
                            }
                        }

                        player.openInventory(inventory);
                        spinItems(inventory, spinningItems, targetPosition, whenFinishedConsumer);
                    } catch (Exception e) {
                        handleFailure(e);
                    }
                });

            } catch (Exception e) {
                Bukkit.getScheduler().runTask(plugin, () -> handleFailure(e));
            }
        });
    }

    /**
     * Spins the items inside the inventory for the animation effect.
     *
     * @param inventory The {@link Inventory} to display spinning items.
     * @param items The list of {@link ItemStack}s to spin.
     * @param targetPosition The position at which the animation should stop.
     * @param whenFinishedConsumer The consumer to execute when the animation finishes.
     */
    private void spinItems(Inventory inventory, List<ItemStack> items, int targetPosition, Consumer<Void> whenFinishedConsumer) {
        final int[] current = {0};
        final long[] tickDelay = {2L};

        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 9; i++) {
                    int index = current[0] + i;
                    if (index < items.size()) {
                        inventory.setItem(9 + i, items.get(index));
                    }
                }

                if (current[0] >= targetPosition || skipAnimation) {
                    if (skipAnimation) {
                        inventory.setItem(13, winningCaseReward.getItemStack());
                    }

                    whenFinishedConsumer.accept(null);

                    for (MenuItem menuItem : MenuConfigValues.CASE_SPIN_MENU_ITEMS) {
                        if (menuItem.hasRequiredPermission(player)) {
                            if (menuItem.doesOnlyAppearAfterFinish()) {
                                ItemStack itemStack = menuItem.getItemStack();
                                for (int slot : menuItem.getSlots()) {
                                    inventory.setItem(slot, itemStack);
                                }
                            }
                        }
                    }

                    List<CaseSpinAnimation> caseSpinAnimationList = caseSpinAnimations.get(player);
                    if (caseSpinAnimationList != null) {
                        caseSpinAnimationList.remove(CaseSpinAnimation.this);
                    }

                    return;
                } else {
                    if (MenuConfigValues.CASE_SPIN_MENU_SOUNDS_SPIN != null) {
                        player.playSound(player.getLocation(), MenuConfigValues.CASE_SPIN_MENU_SOUNDS_SPIN, 1.0f, 1.0f);
                    }
                }

                current[0]++;
                if (current[0] > targetPosition * 0.85) {
                    tickDelay[0] = 12L;
                } else if (current[0] > targetPosition * 0.7) {
                    tickDelay[0] = 8L;
                } else if (current[0] > targetPosition * 0.5) {
                    tickDelay[0] = 6L;
                } else if (current[0] > targetPosition * 0.3) {
                    tickDelay[0] = 4L;
                } else {
                    tickDelay[0] = 2L;
                }

                Bukkit.getScheduler().runTaskLater(plugin, this, tickDelay[0]);
            }
        }, tickDelay[0]);
    }

    /**
     * Handles a failure that occurs during the case spin animation.
     * <p>
     * This method ensures that the player's inventory is closed, a {@link FailedCaseOpenEvent}
     * is triggered, the error is logged, and the current animation is removed from the
     * player's active animations.
     *
     * @param ex The {@link Exception} that caused the animation to fail.
     */
    private void handleFailure(Exception ex) {
        player.closeInventory();
        plugin.getCaseManager().callFailedCaseOpenEvent(new FailedCaseOpenEvent(player.getUniqueId(), crate));
        Debug.error("(CaseSpinAnimation) Animation for case '" + crate.getCaseId() + "' failed: " + ex);

        List<CaseSpinAnimation> caseSpinAnimationList = caseSpinAnimations.get(player);
        if (caseSpinAnimationList != null) {
            caseSpinAnimationList.remove(CaseSpinAnimation.this);
        }
    }
}