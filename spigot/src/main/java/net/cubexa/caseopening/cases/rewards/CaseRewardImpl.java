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
package net.cubexa.caseopening.cases.rewards;

import net.cubexa.caseapi.models.CaseReward;
import net.cubexa.caseapi.models.CaseRewardType;
import net.cubexa.caseapi.models.DurationUnit;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.utils.itemstack.Base64ItemStackConverter;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Abstract implementation of {@link CaseReward}. Provides shared logic and fields
 * for all reward types, including chance, item stack, broadcasting, and limited availability.
 */
public abstract class CaseRewardImpl implements CaseReward {

    protected final CaseRewardType type;
    protected final double chance;
    protected final ItemStack itemStack;
    protected final boolean withBroadcastMessage;
    private int index;

    private final boolean limited;
    private final int maxDraws;
    private int remainingDraws;

    /**
     * Creates a new {@link CaseRewardImpl} with the specified properties.
     *
     * @param type The {@link CaseRewardType} of this reward.
     * @param chance The chance value of this reward.
     * @param itemStack The {@link ItemStack} associated with this reward.
     * @param withBroadcastMessage {@code true} if this reward should broadcast to all players; {@code false} otherwise.
     * @param limited {@code true} if this reward has a limited number of draws; {@code false} otherwise.
     * @param maxDraws The maximum number of draws for this reward if limited.
     * @param remainingDraws The remaining draws for this reward.
     */
    protected CaseRewardImpl(CaseRewardType type, double chance, ItemStack itemStack, boolean withBroadcastMessage, boolean limited, int maxDraws, int remainingDraws) {
        this.type = type;
        this.chance = chance;
        this.itemStack = itemStack;
        this.withBroadcastMessage = withBroadcastMessage;
        this.index = 0;
        this.limited = limited;
        this.maxDraws = maxDraws;
        this.remainingDraws = remainingDraws;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CaseRewardType getType() {
        return type;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getWinChance(double totalChance) {
        if (totalChance <= 0) return 0;
        return (this.chance / totalChance) * 100;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getChance() {
        return chance;
    }

    /**
     * Returns the {@link ItemStack} associated with this reward.
     *
     * @return The reward item stack.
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
    public boolean isWithBroadcastMessage() {
        return withBroadcastMessage;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getIndex() {
        return index;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CaseReward setIndex(int index) {
        this.index = index;
        return this;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isLimited() {
        return limited;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isAvailable() {
        return remainingDraws >= 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getMaxDraws() {
        return maxDraws;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getRemainingDraws() {
        return remainingDraws;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void reduceRemainingDraws() {
        remainingDraws--;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Integer getGemsAmount() {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double getMoneyAmount() {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCommand() {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPermission() {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DurationUnit getPermissionDurationUnit() {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Long getRawPermissionDuration() {
        return null;
    }

    /**
     * Returns the duration of the permission if this reward grants one.
     *
     * @return The {@link Duration} of the permission, or {@code null} if not applicable.
     */
    public Duration getPermissionDuration() {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Boolean> apply(UUID playerUuid) {
        Debug.error("(CaseRewardImpl#apply) Called on a case reward without a specific type");
        throw new UnsupportedOperationException("(CaseRewardImpl#apply) Called on a case reward without specific type");
    }
}