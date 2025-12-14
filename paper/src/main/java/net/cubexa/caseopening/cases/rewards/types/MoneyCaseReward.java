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
package net.cubexa.caseopening.cases.rewards.types;

import net.cubexa.caseapi.models.CaseRewardType;
import net.cubexa.caseopening.cases.rewards.CaseRewardImpl;
import org.bukkit.inventory.ItemStack;

/**
 * Represents a reward of type {@link CaseRewardType}{@code #MONEY}. <br>
 * This reward grants the player a specified amount of in-game money when won.
 */
public class MoneyCaseReward extends CaseRewardImpl {

    private final double amount;

    /**
     * Creates a new {@link MoneyCaseReward} with the specified properties.
     *
     * @param chance The chance value of this reward.
     * @param previewItemStack The {@link ItemStack} displayed as preview in the GUI.
     * @param withBroadcastMessage {@code true} if this reward should broadcast to all players; {@code false} otherwise.
     * @param isLimited {@code true} if this reward has a limited number of draws; {@code false} otherwise.
     * @param maxDraws The maximum number of draws for this reward if limited.
     * @param remainingDraws The remaining draws for this reward.
     * @param amount The amount of money granted when this reward is won.
     */
    public MoneyCaseReward(double chance, ItemStack previewItemStack, boolean withBroadcastMessage, boolean isLimited, int maxDraws, int remainingDraws, double amount) {
        super(CaseRewardType.MONEY, chance, previewItemStack, withBroadcastMessage, isLimited, maxDraws, remainingDraws);
        this.amount = amount;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double getMoneyAmount() {
        return amount;
    }
}