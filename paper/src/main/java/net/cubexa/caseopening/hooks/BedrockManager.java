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

import net.cubexa.caseopening.CaseOpeningPlugin;
import net.cubexa.caseopening.cases.CaseImpl;
import net.cubexa.caseopening.configs.objects.BedrockFormButton;
import net.cubexa.caseopening.configs.values.BedrockAddonConfigValues;
import net.cubexa.caseopening.configs.values.SettingsConfigValues;
import net.cubexa.caseopening.debug.Debug;
import net.cubexa.caseopening.inventories.GUIManager;
import net.cubexa.caseopening.manager.CasePurchaseManager;
import net.cubexa.caseopening.utils.PlayerInventoryUtil;
import net.cubexa.caseopening.utils.messages.MessagesUtil;
import net.cubexa.caseopening.utils.messages.TextFormatUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.component.ButtonComponent;
import org.geysermc.cumulus.form.ModalForm;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.util.FormImage;
import org.geysermc.floodgate.api.FloodgateApi;
import org.geysermc.floodgate.api.player.FloodgatePlayer;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Manager class for handling Bedrock-specific forms using Floodgate and GeyserMC.
 * <p>
 * Provides utilities to display case menus, previews, and purchase confirmations
 * to Bedrock players via forms instead of the standard Bukkit inventories.
 * </p>
 */
public class BedrockManager {

    private static CaseOpeningPlugin plugin;
    private static FloodgateApi floodgateApi;
    
    private static Map<Player, DirectCaseBuySession> directCaseBuySessions;

    private static Pattern STRIP_COLOR_TAGS;

    /**
     * Initializes the Bedrock manager and required resources.
     * <p>
     * Sets up the Floodgate API instance, session map, and regex for stripping color tags.
     */
    public static void init() {
        plugin = CaseOpeningPlugin.getInstance();
        floodgateApi = FloodgateApi.getInstance();

        if (directCaseBuySessions == null) {
            directCaseBuySessions = new ConcurrentHashMap<>();
        }

        STRIP_COLOR_TAGS = Pattern.compile("<[^>]+>");
    }

    /**
     * Opens a Bedrock form for the player if they are a Bedrock player.
     * Falls back to Bukkit GUI if the player is not a Bedrock player.
     *
     * @param player The {@link Player} to show the form.
     * @param menuId The menu identifier.
     * @param confirmCaseBuyMenuCrate The case for confirm-case-buy menu, if applicable.
     * @param openDirectly Whether the case is being opened directly.
     */
    public static void openBedrockFormIfPresent(Player player, String menuId, CaseImpl confirmCaseBuyMenuCrate, boolean openDirectly) {
        Optional.ofNullable(floodgateApi.getPlayer(player.getUniqueId())).ifPresentOrElse(bedrockPlayer -> BedrockManager.sendForm(player, bedrockPlayer, menuId, confirmCaseBuyMenuCrate, openDirectly), () -> {
            if (menuId.equalsIgnoreCase("main-menu")) {
                GUIManager.openMainMenu(player);
            } else if (menuId.equalsIgnoreCase("confirm-case-buy-menu")) {
                GUIManager.openConfirmCaseBuyMenu(player, confirmCaseBuyMenuCrate, openDirectly);
            }
        });
    }

    /**
     * Builds and sends the appropriate Bedrock form based on the menu ID.
     *
     * @param player The {@link Player} to show the form.
     * @param floodgatePlayer The {@link FloodgatePlayer} object.
     * @param menuId The menu identifier.
     * @param confirmCaseBuyMenuCrate The case for confirm-case-buy menu, if applicable.
     * @param openDirectly {@code true} if the case should open directly; {@code false} otherwise.
     */
    private static void sendForm(Player player, FloodgatePlayer floodgatePlayer, String menuId, CaseImpl confirmCaseBuyMenuCrate, boolean openDirectly) {
        player.closeInventory();
        switch (menuId.toLowerCase()) {
            case "main-menu" -> buildAndSendCaseListForm(player, floodgatePlayer, BedrockAddonConfigValues.MAIN_MENU_TITLE, BedrockAddonConfigValues.MAIN_MENU_CASE_IMAGES, BedrockAddonConfigValues.MAIN_MENU_BUTTONS, true);

            case "case-preview-menu" -> buildAndSendCaseListForm(player, floodgatePlayer, BedrockAddonConfigValues.CASE_PREVIEW_MENU_TITLE, BedrockAddonConfigValues.CASE_PREVIEW_MENU_CASE_IMAGES, BedrockAddonConfigValues.CASE_PREVIEW_MENU_BUTTONS, false);

            case "case-buy-menu" -> {
                SimpleForm.Builder formBuilder = SimpleForm.builder();
                formBuilder.title(BedrockAddonConfigValues.CASE_BUY_MENU_TITLE);

                BedrockAddonConfigValues.CASE_BUY_MENU_BUTTONS.stream().sorted(Comparator.comparingInt(BedrockFormButton::getPriority).reversed()).forEach(button -> {
                    if (button.hasRequiredPermission(player)) {
                        if (button.isWithoutImage()) {
                            formBuilder.button(button.getName());
                        } else {
                            formBuilder.button(button.getName(), FormImage.of(getFormImageTypeFromString(button.getImageTypeName()), button.getImageValue()));
                        }
                    }
                });

                formBuilder.validResultHandler((simpleForm, simpleFormResponse) -> handleCaseBuyMenuFormClick(player, floodgatePlayer, simpleFormResponse.clickedButton()));
                floodgatePlayer.sendForm(formBuilder.build());
            }

            case "confirm-case-buy-menu" -> {
                if (confirmCaseBuyMenuCrate == null) {
                    Debug.error("(Bedrock-Addon) The specified case is null - can't open the confirm-case-buy-menu");
                    return;
                }

                ModalForm.Builder formBuilder = ModalForm.builder();
                formBuilder.title(BedrockAddonConfigValues.CONFIRM_CASE_BUY_MENU_TITLE.replace("{case_name}", STRIP_COLOR_TAGS.matcher(confirmCaseBuyMenuCrate.getDisplayName()).replaceAll("")));
                formBuilder.content(BedrockAddonConfigValues.CONFIRM_CASE_BUY_MENU_CONTENT.replace("{case_name}", STRIP_COLOR_TAGS.matcher(confirmCaseBuyMenuCrate.getDisplayName()).replaceAll(""))
                        .replace("{price_amount}", TextFormatUtil.getFormattedCases(confirmCaseBuyMenuCrate.getPrice())).replace("{price_currency}", TextFormatUtil.getGemsUnit(confirmCaseBuyMenuCrate.getPrice())));
                formBuilder.button1(BedrockAddonConfigValues.CONFIRM_CASE_BUY_MENU_CONFIRM_BUTTON_NAME);
                formBuilder.button2(BedrockAddonConfigValues.CONFIRM_CASE_BUY_MENU_DECLINE_BUTTON_NAME);

                formBuilder.validResultHandler((modalForm, modalFormResponse) -> handleConfirmCaseBuyMenuFormClick(player, floodgatePlayer, modalFormResponse.clickedButtonId()));

                directCaseBuySessions.put(player, new DirectCaseBuySession(confirmCaseBuyMenuCrate.getCaseId(), confirmCaseBuyMenuCrate.getPrice(), openDirectly));

                Bukkit.getScheduler().runTaskLater(CaseOpeningPlugin.getInstance(), () -> floodgatePlayer.sendForm(formBuilder.build()), 1);
            }

            default -> Debug.error("(Bedrock-Addon) Unknown menu type: " + menuId);
        }
    }

    /**
     * Builds and sends a list form showing cases with optional Bedrock images and buttons.
     *
     * @param player The {@link Player} to show the form.
     * @param floodgatePlayer The {@link FloodgatePlayer} object.
     * @param title The title of the form.
     * @param imageMap Map of case IDs to {@link BedrockAddonConfigValues.CaseImage}s configurations.
     * @param configButtons List of additional {@link BedrockFormButton}s to display.
     * @param mainMenu {@code true} if this is the main-menu (affects result handling); {@code false} otherwise.
     */
    private static void buildAndSendCaseListForm(Player player, FloodgatePlayer floodgatePlayer, String title, Map<String, BedrockAddonConfigValues.CaseImage> imageMap, List<BedrockFormButton> configButtons, boolean mainMenu) {
        SimpleForm.Builder formBuilder = SimpleForm.builder();
        formBuilder.title(title);

        plugin.getStorage().loadAllCases().thenAcceptAsync(loadedCases -> {
            List<CaseImpl> cases = loadedCases.stream().filter(loadedCase -> loadedCase.getPermission() == null || player.hasPermission(loadedCase.getPermission())).toList();

            cases.forEach(crate -> {
                BedrockAddonConfigValues.CaseImage caseImage = imageMap.get(crate.getCaseId());
                if (caseImage == null) {
                    formBuilder.button(STRIP_COLOR_TAGS.matcher(crate.getDisplayName()).replaceAll(""));
                } else {
                    formBuilder.button(STRIP_COLOR_TAGS.matcher(crate.getDisplayName()).replaceAll(""),
                            FormImage.of(caseImage.imageType(), caseImage.imageValue()));
                }
            });

            configButtons.stream().sorted(Comparator.comparingInt(BedrockFormButton::getPriority).reversed()).forEach(button -> {
                if (button.isWithoutImage()) {
                    formBuilder.button(button.getName());
                } else {
                    formBuilder.button(button.getName(),
                            FormImage.of(getFormImageTypeFromString(button.getImageTypeName()), button.getImageValue()));
                }
            });

            if (mainMenu) {
                formBuilder.validResultHandler((simpleForm, simpleFormResponse) -> handleMainMenuFormClick(player, floodgatePlayer, simpleFormResponse.clickedButton()));
            } else {
                formBuilder.validResultHandler((simpleForm, simpleFormResponse) -> handleCasePreviewMenuFormClick(player, floodgatePlayer, simpleFormResponse.clickedButton()));
            }

            floodgatePlayer.sendForm(formBuilder.build());
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Handles a Bedrock main-menu form click.
     *
     * @param player The {@link Player} who clicked.
     * @param floodgatePlayer The {@link FloodgatePlayer} object.
     * @param button The clicked {@link ButtonComponent}.
     */
    private static void handleMainMenuFormClick(Player player, FloodgatePlayer floodgatePlayer, ButtonComponent button) {
        Component prefix = MessagesUtil.getComponent("prefix");
        String buttonText = button.text();
        Optional<String> optionalAction = BedrockAddonConfigValues.MAIN_MENU_BUTTONS.stream().filter(btn -> btn.getName().equalsIgnoreCase(buttonText)).map(BedrockFormButton::getAction).findFirst();

        if (optionalAction.isPresent()) {
            switch (optionalAction.get().toLowerCase()) {
                case "case-preview-menu" -> sendForm(player, floodgatePlayer, "case-preview-menu", null, false);
                case "case-buy-menu" -> sendForm(player, floodgatePlayer, "case-buy-menu", null, false);
            }
            return;
        }

        plugin.getStorage().loadCaseByRawDisplayName(buttonText).thenAcceptAsync(crate -> {
            if (crate == null) {
                Debug.warn("(Bedrock-Addon) No case found with raw display name: '" + buttonText + "'");
                return;
            }

            if (PlayerInventoryUtil.hasTooFewFreeSlots(player, SettingsConfigValues.CASE_OPENING_NEEDED_FREE_SLOTS)) {
                player.sendMessage(prefix.append(MessagesUtil.getComponent("open-case.not-enough-space", "{needed_free_slots}", String.valueOf(SettingsConfigValues.CASE_OPENING_NEEDED_FREE_SLOTS))));
                return;
            }

            plugin.getStorage().loadPlayerData(player.getUniqueId()).thenAcceptAsync(playerData -> {
                if (playerData.getCases(crate.getCaseId()) >= 1) {
                    crate.open(player, playerData, false);
                } else if (SettingsConfigValues.DIRECTLY_BUY_CASE_ENABLED) {
                    if (SettingsConfigValues.DIRECTLY_BUY_CASE_WITH_CONFIRM_MENU) {
                        sendForm(player, floodgatePlayer, "confirm-case-buy-menu", crate, false);
                    } else {
                        CasePurchaseManager.handleDirectCasePurchase(player, crate.getCaseId(), crate.getPrice(), false, prefix);
                    }
                } else {
                    player.sendMessage(prefix.append(MessagesUtil.getComponent("open-case.no-cases")));
                }
            }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Handles a Bedrock case-preview-menu form click.
     *
     * @param player The {@link Player} who clicked.
     * @param floodgatePlayer The {@link FloodgatePlayer} object.
     * @param button The clicked {@link ButtonComponent}.
     */
    private static void handleCasePreviewMenuFormClick(Player player, FloodgatePlayer floodgatePlayer, ButtonComponent button) {
        String buttonText = button.text();
        Optional<String> optionalAction = BedrockAddonConfigValues.CASE_PREVIEW_MENU_BUTTONS.stream().filter(btn -> btn.getName().equalsIgnoreCase(buttonText)).map(BedrockFormButton::getAction).findFirst();

        if (optionalAction.isPresent()) {
            if (optionalAction.get().equalsIgnoreCase("main-menu")) {
                sendForm(player, floodgatePlayer, "main-menu", null, false);
            }
            return;
        }

        plugin.getStorage().loadCaseByRawDisplayName(buttonText).thenAcceptAsync(crate -> {
            if (crate == null) {
                Debug.warn("(Bedrock-Addon) No case found with raw display name: '" + buttonText + "'");
                return;
            }

            if (GUIManager.getMaxPage(crate) < 0) {
                player.sendMessage(MessagesUtil.getComponent("prefix").append(MessagesUtil.getComponent("case-preview.no-rewards")));
                return;
            }

            GUIManager.openCasePreviewMenu(player, crate, 0, true);
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
    }

    /**
     * Handles a Bedrock case-buy-menu form click.
     *
     * @param player The {@link Player} who clicked.
     * @param floodgatePlayer The {@link FloodgatePlayer} object.
     * @param button The clicked {@link ButtonComponent}.
     */
    private static void handleCaseBuyMenuFormClick(Player player, FloodgatePlayer floodgatePlayer, ButtonComponent button) {
        Optional<String> optionalAction = BedrockAddonConfigValues.CASE_BUY_MENU_BUTTONS.stream().filter(bedrockFormButton -> bedrockFormButton.getName().equalsIgnoreCase(button.text())).map(BedrockFormButton::getAction).findFirst();

        optionalAction.ifPresent(action -> {
            if (action.equalsIgnoreCase("main-menu")) {
                sendForm(player, floodgatePlayer, "main-menu", null, false);
                return;
            }

            CasePurchaseManager.handleCasesPurchase(player, null, action, MessagesUtil.getComponent("prefix"));
        });
    }

    /**
     * Handles a Bedrock confirm-case-buy-menu form click.
     *
     * @param player The {@link Player} who clicked.
     * @param floodgatePlayer The {@link FloodgatePlayer} object.
     * @param buttonId The clicked button ID. By default, {@code 0} stands for confirmation, {@code 1} for declination.
     */
    private static void handleConfirmCaseBuyMenuFormClick(Player player, FloodgatePlayer floodgatePlayer, int buttonId) {
        if (buttonId == 0) {
            DirectCaseBuySession directCaseBuySession = directCaseBuySessions.get(player);

            if (directCaseBuySession == null) {
                Debug.error("(Bedrock-Addon) (confirm-case-buy-menu) No direct-case-buy session saved for the player '" + player.getName() + "'");
                return;
            }

            CasePurchaseManager.handleDirectCasePurchase(player, directCaseBuySession.caseId(), directCaseBuySession.price(), directCaseBuySession.openDirectly, MessagesUtil.getComponent("prefix"));
        } else if (buttonId == 1) {
            sendForm(player, floodgatePlayer, "main-menu", null, false);
        } else {
            Debug.warn("(Bedrock-Addon) (confirm-case-buy-menu) Unrecognized button ID: '" + buttonId + "'");
        }
        directCaseBuySessions.remove(player);
    }

    /**
     * Converts a string to a Bedrock FormImage.Type, defaults to PATH if invalid.
     *
     * @param s The string representation of the image type.
     * @return The {@link FormImage.Type} value.
     */
    private static FormImage.Type getFormImageTypeFromString(String s) {
        try {
            return FormImage.Type.valueOf(s.replace("file", "path").toUpperCase());
        } catch (IllegalArgumentException e) {
            Debug.warn("(Bedrock-Addon) '" + s + "' is not a valid type of an image");
            return FormImage.Type.PATH;
        }
    }

    /**
     * Represents a direct-case-buy session for a player.
     *
     * @param caseId The ID of the case being purchased.
     * @param price The price of the case.
     * @param openDirectly {@code true} if the case should open directly after purchase; {@code false} otherwise.
     */
    public record DirectCaseBuySession(String caseId, int price, boolean openDirectly) { }
}