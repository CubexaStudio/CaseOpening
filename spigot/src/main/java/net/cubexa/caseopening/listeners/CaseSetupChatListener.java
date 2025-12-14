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

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.commands.CaseCommand;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles chat input during case setup sessions. <br>
 * Listens for player messages while a {@link CaseSetupSession} is active and
 * saves new cases, updates the case buy menu, and reloads case IDs.
 */
public class CaseSetupChatListener implements Listener {

    private final CaseOpeningPlugin plugin = CaseOpeningPlugin.getInstance();
    public static final Map<Player, CaseSetupSession> setupSessions = new ConcurrentHashMap<>();

    /**
     * Handles player chat messages for case setup. <br>
     * Cancels the event and processes the message if the player is in a setup session.
     *
     * @param asyncPlayerChatEvent The async chat event triggered by the player.
     */
    @EventHandler
    public void onPlayerChatMessage(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        Player player = asyncPlayerChatEvent.getPlayer();

        CaseSetupSession caseSetupSession = setupSessions.remove(player);
        if (caseSetupSession == null) {
            return;
        }

        asyncPlayerChatEvent.setCancelled(true);

        String messageContent = asyncPlayerChatEvent.getMessage().trim();
        String caseId = caseSetupSession.caseId;
        String displayName = caseSetupSession.displayName;
        ItemStack itemStack = caseSetupSession.itemStack;
        int price = caseSetupSession.price;

        String casePermission = !messageContent.equalsIgnoreCase("none") ? messageContent : null;

        String prefix = MessagesUtil.getMessage("prefix");

        if (casePermission != null && casePermission.length() >= 255) {
            player.sendMessage(prefix + MessagesUtil.getMessage("case-command.create.permission-too-long"));
            return;
        }

        plugin.getStorage().saveCase(new CaseImpl(caseId, displayName, itemStack, price, caseSetupSession.withGlowing, casePermission, new ArrayList<>())).thenAccept(unused2 -> {
            player.sendMessage(prefix + MessagesUtil.getMessage("case-command.create.success", "{case_id}", caseId, "{price}", String.valueOf(price), "{display_name}", displayName));

            plugin.getStorage().loadAllCaseIds().thenAccept(caseIdList -> CaseCommand.caseIds = caseIdList);
        });
    }

    /**
     * Stores temporary data for a player's case setup session.
     *
     * @param caseId The internal ID of the case.
     * @param displayName The display name of the case.
     * @param itemStack The icon {@link ItemStack} for the case.
     * @param withGlowing Whether the icon should glow.
     * @param price The price in gems.
     */
    public record CaseSetupSession(String caseId, String displayName, ItemStack itemStack, boolean withGlowing, int price) { }
}