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

import net.cubexa.caseapi.CaseAPI;
import net.cubexa.caseapi.events.*;
import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.inventories.GUIManager;
import net.cubexa.caseopening.players.PlayerData;
import net.cubexa.caseopening.storage.Storage;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Manages cases and player data. Implements the {@link CaseAPI} interface.
 * Handles opening cases, modifying jewelry (gems), and firing case-related events.
 */
public class CaseManager implements CaseAPI {

    private final CaseOpeningPlugin plugin;
    private final Storage storage;
    private final LinkedHashSet<CaseOpeningEventListener> listeners;

    /**
     * Creates a new {@link CaseManager}.
     * <p>
     * Initializes the plugin instance, the storage handler, and the set of registered event listeners.
     */
    public CaseManager() {
        this.plugin = CaseOpeningPlugin.getInstance();
        this.storage = plugin.getStorage();
        this.listeners = new LinkedHashSet<>();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Boolean> caseExists(String caseId) {
        return storage.loadCase(caseId).thenApply(Objects::nonNull);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Boolean> openCaseWithoutRemove(UUID playerUuid, String caseId) {
        return storage.loadCase(caseId).thenApplyAsync(crate -> {
            if (crate == null) {
                return false;
            }

            Player player = Bukkit.getPlayer(playerUuid);
            if (player == null || !player.isOnline()) {
                return false;
            }

            plugin.getStorage().loadPlayerData(player.getUniqueId()).thenAcceptAsync(playerData -> crate.open(player, playerData, true), runnable -> Bukkit.getScheduler().runTask(plugin, runnable));
            return true;
        }, runnable -> Bukkit.getScheduler().runTask(plugin, runnable));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Boolean> openCaseWithRemove(UUID playerUuid, String caseId) {
        return storage.loadPlayerData(playerUuid).thenComposeAsync(playerData -> {
            Player player = Bukkit.getPlayer(playerUuid);

            if (player == null || !player.isOnline()) {
                return CompletableFuture.completedFuture(false);
            }

            int currentAmount = playerData.getCases(caseId);
            return storage.loadCase(caseId).thenApplyAsync(crate -> {
                if (crate == null) {
                    return false;
                }

                if (currentAmount <= 0) {
                    if (SettingsConfigValues.DIRECTLY_BUY_CASE_ENABLED) {
                        if (SettingsConfigValues.DIRECTLY_BUY_CASE_WITH_CONFIRM_MENU) {
                            GUIManager.openConfirmCaseBuyMenu(player, crate, true);
                        } else {
                            CasePurchaseManager.handleDirectCasePurchase(player, crate.getCaseId(), crate.getPrice(), true, MessagesUtil.getMessage("prefix"));
                        }
                    } else {
                        player.sendMessage(MessagesUtil.getMessage("prefix") + MessagesUtil.getMessage("open-case.no-cases"));
                    }
                    return false;
                }

                crate.open(player, playerData, false);

                return true;
            }, runnable -> Bukkit.getScheduler().runTask(plugin, runnable));
        }, runnable -> Bukkit.getScheduler().runTask(plugin, runnable));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void openCasePreview(UUID playerUuid, String caseId) {
        Player player = Bukkit.getPlayer(playerUuid);

        if (player == null || !player.isOnline()) {
            return;
        }

        storage.loadCase(caseId).thenAcceptAsync(crate -> {
            if (crate == null) {
                return;
            }

            if (GUIManager.getMaxPage(crate) < 0) {
                player.sendMessage(MessagesUtil.getMessage("prefix") + MessagesUtil.getMessage("case-preview.no-rewards"));
                return;
            }

            GUIManager.openCasePreviewMenu(player, crate, 0, true);
        }, runnable -> Bukkit.getScheduler().runTask(plugin, runnable));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setJewelry(UUID playerUuid, int amount) {
        storage.loadPlayerData(playerUuid).thenAccept(playerData -> {
            playerData.setGems(amount);
            storage.savePlayerData(playerData);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addJewelry(UUID playerUuid, int amount) {
        storage.loadPlayerData(playerUuid).thenAccept(playerData -> {
            playerData.addGems(amount);
            storage.savePlayerData(playerData);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void removeJewelry(UUID playerUuid, int amount) {
        storage.loadPlayerData(playerUuid).thenAccept(playerData -> {
            playerData.removeGems(amount);
            storage.savePlayerData(playerData);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setCases(UUID playerUuid, String caseId, int amount) {
        storage.loadPlayerData(playerUuid).thenAccept(playerData -> {
            playerData.setCases(caseId, amount);
            storage.savePlayerData(playerData);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addCases(UUID playerUuid, String caseId, int amount) {
        storage.loadPlayerData(playerUuid).thenAccept(playerData -> {
            playerData.addCases(caseId, amount);
            storage.savePlayerData(playerData);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void removeCases(UUID playerUuid, String caseId, int amount) {
        storage.loadPlayerData(playerUuid).thenAccept(playerData -> {
            playerData.removeCases(caseId, amount);
            storage.savePlayerData(playerData);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Integer> getJewelry(UUID playerUuid) {
        return storage.loadPlayerData(playerUuid).thenApply(PlayerData::getGems);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Integer> getPlayerCases(UUID playerUuid, String caseId) {
        return storage.loadPlayerData(playerUuid).thenApply(playerData -> playerData.getCases(caseId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Integer> getTotalCasesOpened() {
        return storage.loadTotalCasesOpened();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Integer> getTotalCasesOpenedByPlayer(UUID playerUuid) {
        return storage.loadPlayerData(playerUuid).thenApply(PlayerData::getCasesOpened);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerListener(CaseOpeningEventListener caseOpeningEventListener) {
        listeners.add(caseOpeningEventListener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void unregisterListener(CaseOpeningEventListener caseOpeningEventListener) {
        listeners.remove(caseOpeningEventListener);
    }

    /**
     * Calls the {@link CaseOpenEvent} on all registered listeners.
     * <p>
     * The event is passed to every listener in the order they were registered. <br>
     * Returns the cancellation status of the event after all listeners have been called.
     *
     * @param event The {@link CaseOpenEvent} to call.
     * @return {@code true} if the event was cancelled at the end; {@code false} otherwise.
     */
    public boolean callCaseOpenEvent(CaseOpenEvent event) {
        boolean isCancelled = false;
        for (CaseOpeningEventListener listener : listeners) {
            listener.onCaseOpen(event);
            isCancelled = event.isCancelled();
        }
        return isCancelled;
    }

    /**
     * Calls the {@link CaseOpenCompleteEvent} on all registered listeners.
     *
     * @param event The {@link CaseOpenCompleteEvent} to call.
     */
    public void callCaseOpenCompleteEvent(CaseOpenCompleteEvent event) {
        listeners.forEach(listener -> listener.onCaseOpenComplete(event));
    }

    /**
     * Calls the {@link FailedCaseOpenEvent} on all registered listeners.
     *
     * @param event The {@link FailedCaseOpenEvent} to call.
     */
    public void callFailedCaseOpenEvent(FailedCaseOpenEvent event) {
        listeners.forEach(listener -> listener.onFailedCaseOpen(event));
    }

    /**
     * Calls the {@link CaseRewardAnnounceEvent} on all registered listeners.
     * <p>
     * The event is passed to every listener in the order they were registered. <br>
     * Returns the cancellation status of the event after all listeners have been called.
     *
     * @param event The {@link CaseRewardAnnounceEvent} to call.
     * @return {@code true} if the event was cancelled at the end; {@code false} otherwise.
     */
    public boolean callCaseRewardAnnounceEvent(CaseRewardAnnounceEvent event) {
        boolean isCancelled = false;
        for (CaseOpeningEventListener listener : listeners) {
            listener.onCaseRewardAnnounce(event);
            isCancelled = event.isCancelled();
        }
        return isCancelled;
    }
}