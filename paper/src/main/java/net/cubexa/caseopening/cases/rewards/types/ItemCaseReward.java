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
 * Represents a reward of type {@link CaseRewardType}{@code #ITEM}. <br>
 * This reward grants the player a {@link ItemStack} when won.
 */
public class ItemCaseReward extends CaseRewardImpl {

    /**
     * Creates a new {@link ItemCaseReward} with the specified properties.
     *
     * @param chance The chance value of this reward.
     * @param itemStack The {@link ItemStack} given to the player upon winning.
     * @param withBroadcastMessage {@code true} if this reward should broadcast to all players; {@code false} otherwise.
     * @param limited {@code true} if this reward has a limited number of draws; {@code false} otherwise.
     * @param maxDraws The maximum number of draws for this reward if limited.
     * @param remainingDraws The remaining draws for this reward.
     */
    public ItemCaseReward(double chance, ItemStack itemStack, boolean withBroadcastMessage, boolean limited, int maxDraws, int remainingDraws) {
        super(CaseRewardType.ITEM, chance, itemStack, withBroadcastMessage, limited, maxDraws, remainingDraws);
    }
}