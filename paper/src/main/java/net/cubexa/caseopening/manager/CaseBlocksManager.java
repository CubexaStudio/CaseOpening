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
package net.cubexa.caseopening.manager;

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.cases.CaseBlock;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

/**
 * Manages all {@link CaseBlock} instances in loaded worlds. <br>
 * Handles adding, removing, and loading case blocks, as well as holograms and particle effects. <br>
 * Case blocks are stored per world, and holograms are spawned for blocks that require them.
 */
public class CaseBlocksManager {

    private static final CaseOpeningPlugin plugin = CaseOpeningPlugin.getInstance();
    private static final Map<World, HashSet<CaseBlock>> caseBlocks = new HashMap<>();
    private static final Map<Location, List<ArmorStand>> holograms = new HashMap<>();
    private static BukkitTask particleTask = null;

    /**
     * Adds a {@link CaseBlock} to the world and saves it in storage. <br>
     * If the case block has a hologram, it will be spawned automatically.
     *
     * @param caseBlock The case block to add.
     */
    public static void addCaseBlock(CaseBlock caseBlock) {
        plugin.getStorage().saveCaseBlock(caseBlock).thenAcceptAsync(unused -> {
            caseBlocks.computeIfAbsent(caseBlock.getBlock().getWorld(), w -> new HashSet<>()).add(caseBlock);

            if (caseBlock.isWithHologram()) {
                spawnHologram(caseBlock);
            }
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Removes a {@link CaseBlock} from the world and deletes it from storage. <br>
     * Any holograms associated with the block will be removed automatically.
     *
     * @param caseBlock The case block to remove.
     */
    public static void removeCaseBlock(CaseBlock caseBlock) {
        plugin.getStorage().deleteCaseBlock(caseBlock).thenAcceptAsync(unused -> {
            Location location = caseBlock.getBlock().getLocation();

            holograms.getOrDefault(location, Collections.emptyList()).forEach(ArmorStand::remove);
            holograms.remove(location);

            Set<CaseBlock> caseBlocksInWorld = caseBlocks.get(location.getWorld());
            if (caseBlocksInWorld != null) {
                caseBlocksInWorld.remove(caseBlock);
            }
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Gets the {@link CaseBlock} at a specific location.
     *
     * @param location The location to check.
     * @return An {@link Optional} containing the case block if present, otherwise empty.
     */
    public static Optional<CaseBlock> getCaseBlock(Location location) {
        return caseBlocks.getOrDefault(location.getWorld(), new HashSet<>()).stream().filter(cb -> cb.getBlock().getLocation().equals(location)).findFirst();
    }

    /**
     * Loads all case blocks in a given world from storage. <br>
     * Spawns holograms for blocks that have them and starts the particle task if necessary.
     *
     * @param world The world to load case blocks from.
     */
    public static void loadCaseBlocks(World world) {
        if (caseBlocks.containsKey(world)) {
            return;
        }

        plugin.getStorage().loadAllCaseBlocks(world.getName()).thenAcceptAsync(loadedCaseBlocks -> {
            loadedCaseBlocks.forEach(caseBlock -> {
                if (caseBlock.isWithHologram()) {
                    spawnHologram(caseBlock);
                }
            });

            caseBlocks.put(world, loadedCaseBlocks);

            startParticleTask();
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Removes all holograms from all worlds. <br>
     * Useful when disabling the plugin.
     */
    public static void removeAllHolograms() {
        for (List<ArmorStand> armorStands : holograms.values()) {
            armorStands.forEach(ArmorStand::remove);
        }
        holograms.clear();
    }

    /**
     * Starts or restarts the particle task for all case blocks with particles enabled.
     */
    private static void startParticleTask() {
        if (particleTask != null) {
            particleTask.cancel();
        }
        particleTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (HashSet<CaseBlock> caseBlocksHashset : caseBlocks.values()) {
                for (CaseBlock caseBlock : caseBlocksHashset) {
                    if (!caseBlock.isWithParticles() || caseBlock.getParticles() == null) {
                        continue;
                    }

                    Location location = caseBlock.getBlock().getLocation().clone().add(0.5, 1.0, 0.5);
                    if (!location.getWorld().isChunkLoaded(location.getChunk())) {
                        continue;
                    }

                    World world = location.getWorld();
                    if (world == null) {
                        Debug.warn("(CaseBlocksManager -> Scheduler) The world of a case block's location is somehow null");
                        continue;
                    }

                    caseBlock.getBlock().getWorld().spawnParticle(caseBlock.getParticles(), location, 5, 0.3, 0.2, 0.3, 0.01);
                }
            }
        }, 0L, SettingsConfigValues.CASE_BLOCKS_PARTICLE_TICK_INTERVAL);
    }

    /**
     * Spawns a hologram for a given {@link CaseBlock}. <br>
     * The hologram consists of multiple {@link ArmorStand} lines above the block.
     *
     * @param caseBlock The case block for which to spawn the hologram.
     */
    private static void spawnHologram(CaseBlock caseBlock) {
        Location base = caseBlock.getBlock().getLocation().clone().add(0.5, 1.5, 0.5);
        List<ArmorStand> armorStands = new ArrayList<>();
        World world = base.getWorld();
        List<String> lines = caseBlock.getHologramContent();

        if (world == null) {
            Debug.warn("(CaseBlocksManager) The world of a case block's location is somehow null");
            return;
        }

        for (int i = 0; i < lines.size(); i++) {
            ArmorStand stand = world.spawn(base.clone().add(0, -0.25 * i, 0), ArmorStand.class);
            stand.customName(MiniMessage.miniMessage().deserialize(lines.get(i)));
            stand.setRemoveWhenFarAway(false);
            stand.setCustomNameVisible(true);
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setMarker(true);
            stand.setSmall(true);
            armorStands.add(stand);
        }

        holograms.put(caseBlock.getBlock().getLocation(), armorStands);
    }
}