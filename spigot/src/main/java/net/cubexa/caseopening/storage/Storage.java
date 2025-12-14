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
package net.cubexa.caseopening.storage;

import net.cubexa.caseopening.cases.CaseBlock;
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.players.PlayerData;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Represents a storage backend for the CaseOpening plugin.
 * Implementations handle database operations for different database types.
 */
public interface Storage {

    /**
     * Creates the necessary database tables for cases, rewards, players, and case blocks. <br>
     * Tables are only created if they do not already exist.
     *
     * @throws RuntimeException If any operation fails during the process.
     */
    void createTables();

    /**
     * Saves the specified {@link PlayerData} asynchronously to the database. <br>
     * Updates existing entries if the player already exists.
     *
     * @param playerData The {@link PlayerData} to save.
     * @return A {@link CompletableFuture} that completes when the operation is finished.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<Void> savePlayerData(PlayerData playerData);

    /**
     * Loads a {@link PlayerData} object asynchronously for the specified player UUID from the database.
     *
     * @param uuid The UUID of the player to load.
     * @return A {@link CompletableFuture} containing the loaded {@link PlayerData}.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<PlayerData> loadPlayerData(UUID uuid);

    /**
     * Loads the total number of cases opened by all players asynchronously from the database.
     *
     * @return A {@link CompletableFuture} containing the total number of opened cases.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<Integer> loadTotalCasesOpened();

    /**
     * Saves a {@link CaseImpl} asynchronously to the database, including its rewards.
     *
     * @param crate The {@link CaseImpl} to save.
     * @return A {@link CompletableFuture} that completes when the operation is finished.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<Void> saveCase(CaseImpl crate);

    /**
     * Loads all cases asynchronously from the database. <br>
     * The returned list is sorted in alphabetical order of the case IDs.
     *
     * @return A {@link CompletableFuture} containing a {@link List} of all {@link CaseImpl} objects.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<List<CaseImpl>> loadAllCases();

    /**
     * Loads all case IDs asynchronously from the database.
     *
     * @return A {@link CompletableFuture} containing a {@link List} of all case IDs.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<List<String>> loadAllCaseIds();

    /**
     * Loads a single {@link CaseImpl} by its case ID asynchronously from the database.
     *
     * @param caseId The ID of the case to load.
     * @return A {@link CompletableFuture} containing the loaded {@link CaseImpl}, or {@code null} if not found.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<CaseImpl> loadCase(String caseId);

    /**
     * Loads a single {@link CaseImpl} by its raw display name asynchronously from the database. <br>
     * MiniMessage tags are ignored when comparing names.
     *
     * @param rawDisplayName The raw display name of the case to load.
     * @return A {@link CompletableFuture} containing the loaded {@link CaseImpl}, or {@code null} if not found.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<CaseImpl> loadCaseByRawDisplayName(String rawDisplayName);

    /**
     * Deletes a {@link CaseImpl} asynchronously from the database by its case ID.
     *
     * @param caseId The ID of the case to delete.
     * @return A {@link CompletableFuture} that completes when the operation is finished.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<Void> deleteCase(String caseId);

    /**
     * Loads all case blocks for a specific world asynchronously from the database.
     *
     * @param world The name of the world to load case blocks from.
     * @return A {@link CompletableFuture} containing a {@link HashSet} of all {@link CaseBlock} objects in the world.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<HashSet<CaseBlock>> loadAllCaseBlocks(String world);

    /**
     * Saves a {@link CaseBlock} asynchronously to the database. <br>
     * Updates existing entries if the case block already exists.
     *
     * @param caseBlock The {@link CaseBlock} to save.
     * @return A {@link CompletableFuture} that completes when the operation is finished.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<Void> saveCaseBlock(CaseBlock caseBlock);

    /**
     * Deletes a {@link CaseBlock} asynchronously from the database.
     *
     * @param caseBlock The {@link CaseBlock} to delete.
     * @return A {@link CompletableFuture} that completes when the operation is finished.
     * @throws CompletionException If any operation fails during the process.
     */
    CompletableFuture<Void> deleteCaseBlock(CaseBlock caseBlock);

    /**
     * Closes all active database connections and releases the connection pool. <br>
     * Should be called when the plugin is being disabled.
     */
    void closeConnections();
}