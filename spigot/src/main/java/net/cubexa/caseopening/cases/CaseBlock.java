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
package net.cubexa.caseopening.cases;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;

import java.util.List;
import java.util.UUID;

/**
 * Represents a physical case block in the world. Handles information about
 * the block location, case type, ownership, hologram display, and particle effects.
 */
public class CaseBlock {

    private final Block block;
    private final String caseId;
    private final boolean mobileCaseBlock;
    private final UUID blockOwnerUuid;
    private final boolean withHologram;
    private final List<String> hologramContent;
    private final boolean withParticles;
    private final Particle particle;

    /**
     * Creates a new {@link CaseBlock} at the specified location with the given properties.
     *
     * @param blockLocation The {@link Location} of the block in the world.
     * @param caseId The unique identifier of the case connected to this block. Can be null.
     * @param mobileCaseBlock {@code true} if this case block is a mobile case block; {@code false} otherwise.
     * @param blockOwnerUuid The {@link UUID} of the player who owns this block. Can be null.
     * @param withHologram {@code true} if this block should display a hologram; {@code false} otherwise.
     * @param hologramContent The list of strings displayed in the hologram.
     * @param withParticles {@code true} if this block should display particle effects; {@code false} otherwise.
     * @param particle The {@link Particle} type to display if {@code withParticles} is {@code true}.
     */
    public CaseBlock(Location blockLocation, String caseId, boolean mobileCaseBlock, UUID blockOwnerUuid, boolean withHologram, List<String> hologramContent, boolean withParticles, Particle particle) {
        this.block = blockLocation.getWorld().getBlockAt(blockLocation);
        this.caseId = caseId;
        this.mobileCaseBlock = mobileCaseBlock;
        this.blockOwnerUuid = blockOwnerUuid;
        this.withHologram = withHologram;
        this.hologramContent = hologramContent;
        this.withParticles = withParticles;
        this.particle = particle;
    }

    /**
     * Returns the {@link Block} representing this case block.
     *
     * @return The block in the world.
     */
    public Block getBlock() {
        return block;
    }

    /**
     * Checks whether this block is connected to a case.
     *
     * @return {@code true} if connected to a case; {@code false} otherwise.
     */
    public boolean isConnectedWithCase() {
        return caseId != null;
    }

    /**
     * Returns the {@link net.cubexa.caseapi.models.Case} ID associated with this block.
     *
     * @return The case ID, or {@code null} if not connected.
     */
    public String getCaseId() {
        return caseId;
    }

    /**
     * Returns whether this block displays a hologram.
     *
     * @return {@code true} if a hologram is displayed; {@code false} otherwise.
     */
    public boolean isWithHologram() {
        return withHologram;
    }

    /**
     * Returns the hologram content for this block.
     *
     * @return A list of strings displayed in the hologram.
     */
    public List<String> getHologramContent() {
        return hologramContent;
    }

    /**
     * Returns whether this block displays particles.
     *
     * @return {@code true} if particles are displayed; {@code false} otherwise.
     */
    public boolean isWithParticles() {
        return withParticles;
    }

    /**
     * Returns the {@link Particle} type displayed by this block.
     *
     * @return The particle effect.
     */
    public Particle getParticles() {
        return particle;
    }

    /**
     * Checks whether this is a solid case block (not movable).
     *
     * @return {@code true} if the block is solid; {@code false} otherwise.
     */
    public boolean isSolidCaseBlock() {
        return !mobileCaseBlock;
    }

    /**
     * Returns the {@link UUID} of the player who owns this block.
     *
     * @return The owner's UUID.
     */
    public UUID getBlockOwnerUuid() {
        return blockOwnerUuid;
    }
}