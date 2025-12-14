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

import io.papermc.paper.event.player.AsyncChatEvent;
import net.cubexa.caseopening.cases.CaseBlock;
import net.cubexa.caseopening.manager.CaseBlocksManager;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles chat input for adding new {@link CaseBlock} instances. <br>
 * Cancels the player's chat event if they are currently in a {@link CaseBlockSetupSession} and
 * adds the configured case block to the world via {@link CaseBlocksManager}.
 */
public class CaseBlockSetupChatListener implements Listener {

    public static final Map<Player, CaseBlockSetupSession> setupSessions = new ConcurrentHashMap<>();

    /**
     * Handles player chat messages during case block setup. <br>
     * Cancels the message event and adds a {@link CaseBlock}
     * based on the setup session data.
     *
     * @param asyncChatEvent The async chat event triggered by the player.
     */
    @EventHandler
    public void onPlayerChatMessage(AsyncChatEvent asyncChatEvent) {
        Player player = asyncChatEvent.getPlayer();

        CaseBlockSetupSession caseBlockSetupSession = setupSessions.remove(player);
        if (caseBlockSetupSession == null) {
            return;
        }

        asyncChatEvent.setCancelled(true);

        String messageContent = ((TextComponent) asyncChatEvent.message()).content().trim();
        CaseBlocksManager.addCaseBlock(new CaseBlock(caseBlockSetupSession.block.getLocation(), !messageContent.equalsIgnoreCase("all") ? messageContent : null, false, null, caseBlockSetupSession.withHologram, caseBlockSetupSession.hologramContent, caseBlockSetupSession.withParticles, caseBlockSetupSession.particles));

        player.sendMessage(MessagesUtil.getComponent("prefix").append(MessagesUtil.getComponent("case-command.add-block.success")));
    }

    /**
     * Stores temporary data for a player's case block setup session.
     *
     * @param block The {@link Block} that will become a case block.
     * @param withHologram Whether the case block should display a hologram.
     * @param hologramContent The lines of text for the hologram.
     * @param withParticles Whether the case block should emit particles.
     * @param particles The type of {@link Particle}s to emit.
     */
    public record CaseBlockSetupSession(Block block, boolean withHologram, List<String> hologramContent, boolean withParticles, Particle particles) { }
}