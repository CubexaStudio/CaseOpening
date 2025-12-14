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

import net.cubexa.caseopening.animations.CaseSpinAnimation;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

/**
 * Protects players from picking up items while a case spin animation is active. <br>
 * Cancels {@link EntityPickupItemEvent} if the player has ongoing {@link CaseSpinAnimation}s.
 */
public class PlayerProtectionListener implements Listener {

    /**
     * Cancels item pickup attempts for players who currently have active case spin animations.
     *
     * @param entityPickupItemEvent The event triggered when an entity picks up an item.
     */
    @EventHandler
    public void onItemPickUpAttempt(EntityPickupItemEvent entityPickupItemEvent) {
        if (!(entityPickupItemEvent.getEntity() instanceof Player player)) {
            return;
        }

        if (!CaseSpinAnimation.caseSpinAnimations.containsKey(player)) {
            return;
        }
        if (CaseSpinAnimation.caseSpinAnimations.get(player).isEmpty()) {
            return;
        }

        entityPickupItemEvent.setCancelled(true);
    }
}