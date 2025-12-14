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
package net.cubexa.caseopening.inventories;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

/**
 * Custom implementation of {@link InventoryHolder} with an associated ID. <br>
 * Used to identify and manage inventories with a unique identifier.
 */
public class CustomInventoryHolder implements InventoryHolder {

    private final String id;
    private Inventory inventory;

    /**
     * Creates a new {@link CustomInventoryHolder} with the given unique ID.
     *
     * @param id The unique identifier for this inventory holder.
     */
    public CustomInventoryHolder(String id) {
        this.id = id;
    }

    /**
     * Sets the inventory for this holder.
     *
     * @param inventory The {@link Inventory} to associate with this holder.
     */
    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    /**
     * Returns the unique ID of this inventory holder.
     *
     * @return The unique identifier string.
     */
    public String getId() {
        return id;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public @NotNull Inventory getInventory() {
        return this.inventory;
    }
}