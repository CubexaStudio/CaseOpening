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
package net.cubexa.caseopening.utils;

import net.cubexa.caseopening.animations.CaseSpinAnimation;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Provides utility methods for managing and checking player inventories.
 */
public class PlayerInventoryUtil {

    /**
     * Checks if a player has too few free slots to safely receive rewards from ongoing case openings.
     * <p>
     * The method considers both empty inventory slots and the number of cases the player is currently opening.
     *
     * @param player The {@link Player} whose inventory is checked.
     * @param neededFreeSlots The minimum number of free slots required for receiving new items.
     * @return {@code true} if the player does not have enough free slots for all rewards; {@code false} otherwise.
     */
    public static boolean hasTooFewFreeSlots(Player player, int neededFreeSlots) {
        Inventory inventory = player.getInventory();

        int freeSlots = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack itemStack = inventory.getItem(i);
            if (itemStack == null || itemStack.getType().isAir()) {
                freeSlots++;
            }
        }

        return freeSlots < neededFreeSlots + (CaseSpinAnimation.caseSpinAnimations.containsKey(player) ? CaseSpinAnimation.caseSpinAnimations.get(player).size() : 0);
    }
}