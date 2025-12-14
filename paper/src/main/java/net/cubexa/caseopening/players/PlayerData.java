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
package net.cubexa.caseopening.players;

import net.cubexa.caseopening.debug.Debug;
import org.bukkit.Bukkit;

import java.util.Map;
import java.util.UUID;

/**
 * Represents the data of a player, including their unique ID, gems, cases, and the number of cases opened.
 */
public class PlayerData {

    private final UUID playerUuid;
    private int gems;
    private int casesOpened;
    private final Map<String, Integer> cases;

    /**
     * Constructs a new {@code PlayerData} instance.
     *
     * @param playerUuid The UUID of the player.
     * @param gems The number of gems the player has.
     * @param casesOpened The total number of cases opened by the player.
     * @param casesMap A map of case IDs to their amounts.
     */
    public PlayerData(UUID playerUuid, int gems, int casesOpened, Map<String, Integer> casesMap) {
        this.playerUuid = playerUuid;
        this.gems = gems;
        this.casesOpened = casesOpened;
        this.cases = casesMap;
    }

    /**
     * Gets the UUID of the player.
     *
     * @return The {@link UUID} of the player.
     */
    public UUID getPlayerUuid() {
        return playerUuid;
    }

    /**
     * Gets the current amount of gems the player has.
     *
     * @return The number of gems.
     */
    public int getGems() {
        return gems;
    }

    /**
     * Sets the amount of gems for the player.
     * If the given amount is negative, the operation is ignored and a warning is logged.
     *
     * @param amount The new amount of gems to set.
     */
    public void setGems(int amount) {
        if (amount < 0) {
            Debug.warn("(PlayerData) Attempted to set a negative amount of jewelry for " + Bukkit.getOfflinePlayer(playerUuid).getName());
            return;
        }
        gems = amount;
    }

    /**
     * Adds a specified amount of gems to the player.
     *
     * @param amount The amount of gems to add.
     */
    public void addGems(int amount) {
        gems += amount;
    }

    /**
     * Removes a specified amount of gems from the player.
     * If the player does not have enough gems, the operation is ignored and a warning is logged.
     *
     * @param amount The amount of gems to remove.
     */
    public void removeGems(int amount) {
        if (gems < amount) {
            Debug.warn("(PlayerData) Attempted to remove more jewelry than available for " + Bukkit.getOfflinePlayer(playerUuid).getName());
            return;
        }
        gems -= amount;
    }

    /**
     * Gets the map of case IDs to their amounts for the player.
     *
     * @return A {@link Map} mapping case IDs to amounts.
     */
    public Map<String, Integer> getCasesMap() {
        return cases;
    }

    /**
     * Gets the amount of a specific case the player owns.
     *
     * @param caseId The ID of the case.
     * @return The amount of this case the player has, or 0 if none.
     */
    public int getCases(String caseId) {
        return cases.getOrDefault(caseId, 0);
    }

    /**
     * Sets the amount of a specific case for the player.
     * If the amount is negative, the operation is ignored and a warning is logged.
     *
     * @param caseId The ID of the case.
     * @param amount The amount to set.
     */
    public void setCases(String caseId, int amount) {
        if (amount < 0) {
            Debug.warn("(PlayerData) Attempted to set a negative amount of cases for " + Bukkit.getOfflinePlayer(playerUuid).getName() + " (" + caseId + ")");
            return;
        }
        cases.put(caseId, amount);
    }

    /**
     * Adds a specified amount of a specific case to the player.
     *
     * @param caseId The ID of the case.
     * @param amount The amount to add.
     */
    public void addCases(String caseId, int amount) {
        cases.merge(caseId, amount, Integer::sum);
    }

    /**
     * Removes a specified amount of a specific case from the player.
     * If the player does not have enough cases, the operation is ignored and a warning is logged.
     *
     * @param caseId The ID of the case.
     * @param amount The amount to remove.
     */
    public void removeCases(String caseId, int amount) {
        if (!cases.containsKey(caseId)) {
            return;
        }
        int oldAmount = cases.get(caseId);
        if (oldAmount < amount) {
            Debug.warn("(PlayerData) Attempted to remove more cases than available for " + Bukkit.getOfflinePlayer(playerUuid).getName() + " (" + caseId + ")");
            return;
        }
        cases.replace(caseId, (oldAmount - amount));
    }

    /**
     * Gets the total number of cases the player has opened.
     *
     * @return The total number of opened cases.
     */
    public int getCasesOpened() {
        return casesOpened;
    }

    /**
     * Increments the number of cases the player has opened by one.
     */
    public void incrementCasesOpened() {
        casesOpened++;
    }

    /**
     * Returns a string representation of the player's data,
     * including UUID, name, gems, cases opened, and all cases with amounts.
     *
     * @return A string describing the player's data.
     */
    @Override
    public String toString() {
        String playerName = Bukkit.getOfflinePlayer(playerUuid).getName();
        StringBuilder stringBuilder = new StringBuilder().append("(PlayerData) UUID: ").append(playerUuid).append(" | Name: ").append(playerName != null ? playerName : "Unknown").append(" | Gems: ").append(gems).append(" | CasesOpened: ").append(casesOpened).append(" | Cases: ");
        if (cases.isEmpty()) {
            stringBuilder.append("none");
        } else {
            cases.forEach((caseId, amount) -> stringBuilder.append(amount).append("x ").append(caseId).append("; "));
            stringBuilder.setLength(stringBuilder.length() - 2);
        }
        return stringBuilder.toString();
    }
}