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
package net.cubexa.caseopening.hooks;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.players.PlayerData;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PlaceholderAPI expansion for the CaseOpening plugin.
 * <p>
 * Provides placeholders for player gems, individual case counts,
 * total cases opened, and other related statistics.
 * <p>
 * Supports caching of {@link PlayerData} and total cases to reduce database load.
 */
public class CaseOpeningPlaceholders extends PlaceholderExpansion {

    private final CaseOpeningPlugin plugin;

    private final Map<UUID, TimedCache<PlayerData>> playerDataCache = new ConcurrentHashMap<>();
    private TimedCache<Integer> totalCasesCache = new TimedCache<>(0, 0);

    /**
     * Constructs the PlaceholderExpansion and registers it with PlaceholderAPI.
     */
    public CaseOpeningPlaceholders() {
        this.plugin = CaseOpeningPlugin.getInstance();
        register();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public @NotNull String getIdentifier() {
        return "caseopening";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public @NotNull String getName() {
        return "CaseOpening";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public @NotNull String getAuthor() {
        return "Cubexa Studio";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginVersion();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        String[] args = params.split("_");
        if (args.length == 1) {
            return switch (args[0].toLowerCase()) {
                case "gems" -> String.valueOf(getCachedPlayerData(offlinePlayer.getUniqueId()).getGems());
                case "cases-opened" -> String.valueOf(getCachedPlayerData(offlinePlayer.getUniqueId()).getCasesOpened());
                case "total-cases-opened" -> String.valueOf(getCachedTotalCasesOpened());
                default -> "";
            };
        } else if (args.length == 2 && args[0].equalsIgnoreCase("cases")) {
            PlayerData data = getCachedPlayerData(offlinePlayer.getUniqueId());
            return String.valueOf(data.getCases(args[1]));
        }
        return "";
    }

    /**
     * Retrieves cached player data or loads it from storage if expired or absent.
     *
     * @param playerUuid The UUID of the player.
     * @return The cached {@link PlayerData} object.
     */
    private PlayerData getCachedPlayerData(UUID playerUuid) {
        TimedCache<PlayerData> cache = playerDataCache.compute(playerUuid, (uuid, existing) -> {
            if (existing == null || existing.isExpired()) {
                CompletableFuture<PlayerData> future = plugin.getStorage().loadPlayerData(uuid);
                future.thenAccept(loadedPlayerData -> playerDataCache.put(uuid, new TimedCache<>(loadedPlayerData, System.currentTimeMillis())));
                return existing != null ? existing : new TimedCache<>(future.join(), System.currentTimeMillis());
            }
            return existing;
        });
        return cache.value;
    }

    /**
     * Retrieves the cached total cases opened or reloads it from storage if expired.
     *
     * @return The total number of cases opened across all players.
     */
    private Integer getCachedTotalCasesOpened() {
        if (totalCasesCache.isExpired()) {
            CompletableFuture<Integer> future = plugin.getStorage().loadTotalCasesOpened();
            future.thenAcceptAsync(total -> totalCasesCache = new TimedCache<>(total, System.currentTimeMillis()));
        }
        return totalCasesCache.value;
    }

    /**
     * Simple container for cached values with a timestamp. <br>
     * Used to determine expiration for PlaceholderAPI caching.
     *
     * @param value The wrapped value of the timed cache.
     * @param timestamp The timestamp of the timed cache.
     * @param <T> The type of the cached value.
     */
    private record TimedCache<T>(T value, long timestamp) {

        /**
         * Checks whether the cached value is expired based on the configured duration.
         *
         * @return True if expired, false otherwise.
         */
        public boolean isExpired() {
            return System.currentTimeMillis() - timestamp > SettingsConfigValues.PLACEHOLDER_API_CACHE_DURATION;
        }
    }
}