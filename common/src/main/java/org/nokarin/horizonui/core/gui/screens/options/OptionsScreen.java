/**
 * All Rights Reserved
 * <p>
 * Copyright © 2026 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the HorizonUI project.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or entity using the Project under this License.
 *    - "Background Assets" refers to visual background files (static or animated) supported by the Project via external resource packs.
 * <p>
 * 2. Grant of License:
 *    You are granted a personal, non-exclusive, non-transferable, and revocable license to use the Project strictly for **non-commercial** and **personal** purposes only, subject to the terms of this License.
 * <p>
 * 3. Restrictions:
 *    You May NOT:
 *    a. Sell, license, rent, or otherwise commercialize the Project or any modifications of it;
 *    b. Modify, decompile, reverse engineer, adapt, or create derivative works based on the Project (excluding Background Assets);
 *    c. Remove or alter any copyright notices;
 *    d. Redistribute the Project in any form except through official links as stated in Section 13;
 *    e. Use monetized links (e.g., ad shorteners, paid mirrors) to distribute the Project;
 *    f. Use the Project in any way that is unlawful, misleading, or harmful to the community or the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is intended for free, non-commercial use. Monetization (such as ads, subscriptions, or paid access) that relies directly on the Project is not allowed unless explicitly permitted in writing.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    HorizonUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
 * <p>
 * 6. Ownership:
 *    All rights, title, and interest in the Project remain with the Author. This License grants usage rights only—it does not transfer ownership of the Project or any part thereof.
 * <p>
 * 7. Termination:
 *    This License remains valid only while You comply with its terms. If You violate any part of it (such as by redistributing or modifying the Project without permission), Your license will be considered **revoked immediately**. You must cease all use and delete all copies of the Project. Continued use or distribution after termination may result in takedown requests or legal action via platforms or applicable law. The Author may take appropriate action to enforce this.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" without warranty of any kind. The Author makes no guarantees of performance, stability, or fitness for any purpose.
 * <p>
 * 9. Limitation of Liability:
 *    The Author shall not be held liable for any damages (including data loss, system failure, or other consequences) resulting from the use of the Project.
 * <p>
 * 10. Governing Law:
 *    This Agreement is governed by the applicable laws of the Author's country (Indonesia) or the user’s local jurisdiction where appropriate.
 *    Legal disputes may be addressed through the terms of service of the hosting platform (e.g., Modrinth, CurseForge).
 * <p>
 * 11. Entire Agreement:
 *    This document constitutes the entire License agreement between You and the Author regarding the use of the Project.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right to update this License. Material changes will be announced at least 30 days in advance on official channels.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You may show the Project in videos, livestreams, or screenshots, as long as the Project is not the main monetized content.
 *    b. You may share the Project only by linking to the official pages (GitHub, Modrinth, CurseForge, etc.).
 *    c. Re-uploading the mod is prohibited unless authorized.
 *    d. Clear attribution to the Author ("nokarin") is required in any redistributable or public-facing content involving the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.horizonui.core.gui.screens.options;

import org.nokarin.horizonui.core.gui.button.TextButton;

import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.sounds.SoundSource;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.client.gui.screens.options.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import org.jetbrains.annotations.NotNull;
import org.nokarin.horizonui.utils.ModUtils;

import java.util.ArrayList;
import java.util.List;

public class OptionsScreen extends Screen {
    private static final float sidebarWidth_PERCENT = 0.10f;
    private static final int SIDEBAR_MIN_WIDTH = 180;
    private static final int SIDEBAR_MAX_WIDTH = 250;

    private static final float buttonHeight_SCALE = 0.020f;
    private static final int BUTTON_MIN_HEIGHT = 24;
    private static final int BUTTON_MAX_HEIGHT = 40;

    private static final int BUTTON_SPACING = 2;
    private static final int SIDEBAR_PADDING = 8;

    private static final float contentPadding_SCALE = 0.015f;
    private static final int CONTENT_MIN_PADDING = 12;
    private static final int CONTENT_MAX_PADDING = 30;

    private static final float optionHeight_SCALE = 0.022f;
    private static final int OPTION_MIN_HEIGHT = 20;
    private static final int OPTION_MAX_HEIGHT = 32;

    private static final int OPTION_SPACING = 6;
    private static final int SECTION_SPACING = 20;

    private static final float headerHeight_SCALE = 0.04f;
    private static final int HEADER_MIN_HEIGHT = 40;
    private static final int HEADER_MAX_HEIGHT = 60;

    private static final int SIDEBAR_BG = 0xFF0E0E10;
    private static final int SIDEBAR_DIVIDER = 0xFF1A1A1F;
    private static final int CONTENT_BG = 0xFF14141A;
    private static final int SELECTED_CATEGORY_BG = 0xFF2B5278;
    private static final int HOVER_CATEGORY_BG = 0xFF1A3A52;
    private static final int SECTION_TITLE_COLOR = 0xFFFFFFFF;
    private static final int SECTION_SUBTITLE_COLOR = 0xFFAAAAAA;
    private static final int SCROLLBAR_TRACK = 0x30FFFFFF;
    private static final int SCROLLBAR_THUMB = 0x80FFFFFF;
    private static final int ACCENT_COLOR = 0xFF4A9EFF;
    private static final int HEADER_BG = 0xFF0E0E10;

    private final Screen parent;
    private final List<OptionCategory> categories = new ArrayList<>();
    private OptionCategory selectedCategory;
    private OptionCategory hoveredCategory;

    private int sidebarWidth;
    private int buttonHeight;
    private int contentPadding;
    private int optionHeight;
    private int headerHeight;

    private int contentAreaX;
    private int contentAreaY;
    private int contentAreaWidth;
    private int contentAreaHeight;

    private double sidebarScrollOffset = 0;
    private int sidebarTotalHeight = 0;
    private int sidebarVisibleHeight = 0;

    private double contentScrollOffset = 0;
    private int contentTotalHeight = 0;
    private int contentVisibleHeight = 0;

    private final List<AbstractWidget> sidebarButtons = new ArrayList<>();
    private final List<AbstractWidget> contentWidgets = new ArrayList<>();

    private final List<SectionHeader> sectionHeaders = new ArrayList<>();

    public OptionsScreen(Screen parent) {
        super(Component.translatable("options.title"));
        this.parent = parent;
        initializeCategories();
    }

    private void openSodiumScreen() {
        try {
            assert this.minecraft != null;
            Class<?> sodiumClass;

            try {
                sodiumClass = Class.forName("net.caffeinemc.mods.sodium.client.gui.SodiumOptionsGUI");
            } catch (ClassNotFoundException e2) {
                System.err.println("Could not find Sodium class");
                return;
            }

            try {
                java.lang.reflect.Method createMethod = sodiumClass.getMethod("createScreen", Screen.class);
                Object sodiumScreen = createMethod.invoke(null, this.parent);
                this.minecraft.setScreen((Screen) sodiumScreen);
                return;
            } catch (NoSuchMethodException ignored) {}

            Object sodiumScreen = sodiumClass.getConstructor(Screen.class).newInstance(this.parent);
            this.minecraft.setScreen((Screen) sodiumScreen);
        } catch (Exception e) {
            System.err.println("Failed to open Sodium screen:");
            e.printStackTrace();
        }
    }

    private void initializeCategories() {
        categories.add(new OptionCategory("Video Settings", "Graphics and rendering", CategoryType.VIDEO, "video"));
        categories.add(new OptionCategory("Controls", "Keyboard and mouse", CategoryType.CONTROLS, "controls"));
        categories.add(new OptionCategory("Language", "Localization options", CategoryType.LANGUAGE, "language"));
        categories.add(new OptionCategory("Chat Settings", "Chat appearance and behavior", CategoryType.CHAT, "chat"));
        categories.add(new OptionCategory("Resource Packs", "Texture and asset packs", CategoryType.RESOURCE_PACKS, "resources"));
        categories.add(new OptionCategory("Accessibility", "Accessibility features", CategoryType.ACCESSIBILITY, "accessibility"));
        categories.add(new OptionCategory("Skin Customization", "Player appearance", CategoryType.SKIN, "skin"));
        categories.add(new OptionCategory("Music & Sounds", "Audio settings", CategoryType.SOUNDS, "sounds"));
        categories.add(new OptionCategory("Online Settings", "Multiplayer options", CategoryType.ONLINE, "online"));

        selectedCategory = categories.getFirst();
    }

    @Override
    protected void init() {
        super.init();

        calculateResponsiveDimensions();

        contentAreaX = sidebarWidth;
        contentAreaY = headerHeight;
        contentAreaWidth = this.width - sidebarWidth;
        contentAreaHeight = this.height - headerHeight;

        initSidebar();
        loadCategoryContent(selectedCategory);
    }

    private void calculateResponsiveDimensions() {
        sidebarWidth = Mth.clamp(
                (int)(this.width * sidebarWidth_PERCENT),
                SIDEBAR_MIN_WIDTH,
                SIDEBAR_MAX_WIDTH
        );

        buttonHeight = Mth.clamp(
                (int)(this.height * buttonHeight_SCALE),
                BUTTON_MIN_HEIGHT,
                BUTTON_MAX_HEIGHT
        );

        contentPadding = Mth.clamp(
                (int)(this.width * contentPadding_SCALE),
                CONTENT_MIN_PADDING,
                CONTENT_MAX_PADDING
        );

        optionHeight = Mth.clamp(
                (int)(this.height * optionHeight_SCALE),
                OPTION_MIN_HEIGHT,
                OPTION_MAX_HEIGHT
        );

        headerHeight = Mth.clamp(
                (int)(this.height * headerHeight_SCALE),
                HEADER_MIN_HEIGHT,
                HEADER_MAX_HEIGHT
        );
    }

    private void initSidebar() {
        for (AbstractWidget widget : sidebarButtons) {
            this.removeWidget(widget);
        }
        sidebarButtons.clear();
        sidebarVisibleHeight = this.height - headerHeight - (SIDEBAR_PADDING * 2) - buttonHeight - BUTTON_SPACING;

        int yPos = headerHeight + SIDEBAR_PADDING;

        for (OptionCategory category : categories) {
            TextButton button = new TextButton(
                    SIDEBAR_PADDING,
                    yPos,
                    sidebarWidth - (SIDEBAR_PADDING * 2),
                    buttonHeight,
                    Component.literal(category.name()),
                    btn -> selectCategory(category),
                    TextButton.TextAlign.LEFT
            );
            sidebarButtons.add(button);
            this.addRenderableWidget(button);
            yPos += buttonHeight + BUTTON_SPACING;

            if (ModUtils.isModLoaded("sodium") && category.type() == CategoryType.VIDEO) {
                int subButtonIndent = 10;
                TextButton sodiumButton = new TextButton(
                        SIDEBAR_PADDING + subButtonIndent,
                        yPos,
                        sidebarWidth - (SIDEBAR_PADDING * 2) - subButtonIndent,
                        buttonHeight - 4,
                        Component.literal("└── Open Sodium Screen"),
                        btn -> openSodiumScreen(),
                        TextButton.TextAlign.LEFT
                );
                sidebarButtons.add(sodiumButton);
                this.addRenderableWidget(sodiumButton);
                yPos += (buttonHeight - 4) + BUTTON_SPACING;
            }
        }

        TextButton backButton = new TextButton(
                SIDEBAR_PADDING,
                this.height - SIDEBAR_PADDING - buttonHeight,
                sidebarWidth - (SIDEBAR_PADDING * 2),
                buttonHeight,
                Component.translatable("gui.done"),
                btn -> {
                    assert this.minecraft != null;
                    this.minecraft.setScreen(parent);
                },
                TextButton.TextAlign.CENTER
        );
        sidebarButtons.add(backButton);
        this.addRenderableWidget(backButton);

        sidebarTotalHeight = yPos + SIDEBAR_PADDING;
    }

    private void selectCategory(OptionCategory category) {
        this.selectedCategory = category;
        contentScrollOffset = 0;

        for (AbstractWidget widget : contentWidgets) {
            this.removeWidget(widget);
        }
        contentWidgets.clear();
        sectionHeaders.clear();

        loadCategoryContent(category);
    }

    private void loadCategoryContent(OptionCategory category) {
        for (AbstractWidget widget : contentWidgets) {
            this.removeWidget(widget);
        }
        contentWidgets.clear();
        sectionHeaders.clear();
        contentVisibleHeight = this.height - headerHeight - (contentPadding * 2);

        assert this.minecraft != null;
        int yPos = contentAreaY + contentPadding;
        int xPos = contentAreaX + contentPadding;
        int widgetWidth = contentAreaWidth - (contentPadding * 2) - 16;

        switch (category.type()) {
            case VIDEO -> yPos = createVideoSettings(xPos, yPos, widgetWidth);
            case CONTROLS -> yPos = createControlsSettings(xPos, yPos, widgetWidth);
            case LANGUAGE -> yPos = createLanguageSettings(xPos, yPos, widgetWidth);
            case CHAT -> yPos = createChatSettings(xPos, yPos, widgetWidth);
            case RESOURCE_PACKS -> yPos = createResourcePacksSettings(xPos, yPos, widgetWidth);
            case ACCESSIBILITY -> yPos = createAccessibilitySettings(xPos, yPos, widgetWidth);
            case SKIN -> yPos = createSkinSettings(xPos, yPos, widgetWidth);
            case SOUNDS -> yPos = createSoundSettings(xPos, yPos, widgetWidth);
            case ONLINE -> yPos = createOnlineSettings(xPos, yPos, widgetWidth);
        }

        contentTotalHeight = yPos + contentPadding - contentAreaY;

        for (AbstractWidget widget : contentWidgets) {
            this.addRenderableWidget(widget);
        }
    }

    private int createVideoSettings(int x, int y, int width) {
        assert this.minecraft != null;

        y = addSectionTitle("Graphics", "Rendering quality settings", y);

        y = addOptionWidget(this.minecraft.options.graphicsMode(), x, y, width);
        y = addOptionWidget(this.minecraft.options.renderDistance(), x, y, width);
        y = addOptionWidget(this.minecraft.options.simulationDistance(), x, y, width);
        y = addOptionWidget(this.minecraft.options.prioritizeChunkUpdates(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Quality", "Visual quality options", y);

        y = addOptionWidget(this.minecraft.options.ambientOcclusion(), x, y, width);
        y = addOptionWidget(this.minecraft.options.particles(), x, y, width);
        y = addOptionWidget(this.minecraft.options.cloudStatus(), x, y, width);
        y = addOptionWidget(this.minecraft.options.entityShadows(), x, y, width);
        y = addOptionWidget(this.minecraft.options.entityDistanceScaling(), x, y, width);
        y = addOptionWidget(this.minecraft.options.mipmapLevels(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Performance", "Frame rate and optimization", y);

        y = addOptionWidget(this.minecraft.options.framerateLimit(), x, y, width);
        y = addOptionWidget(this.minecraft.options.enableVsync(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Display", "Screen and interface settings", y);

        y = addOptionWidget(this.minecraft.options.guiScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.fullscreen(), x, y, width);
        y = addOptionWidget(this.minecraft.options.gamma(), x, y, width);
        y = addOptionWidget(this.minecraft.options.bobView(), x, y, width);
        y = addOptionWidget(this.minecraft.options.attackIndicator(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Effects", "Visual effect settings", y);

        y = addOptionWidget(this.minecraft.options.screenEffectScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.fovEffectScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.showAutosaveIndicator(), x, y, width);
        y = addOptionWidget(this.minecraft.options.glintSpeed(), x, y, width);
        y = addOptionWidget(this.minecraft.options.glintStrength(), x, y, width);

        return y;
    }

    private int createControlsSettings(int x, int y, int width) {
        y = addSectionTitle("Keybindings", "Configure keyboard controls", y);

        y = addActionButton("Configure Controls...", x, y, width, btn -> {
            assert this.minecraft != null;
            this.minecraft.setScreen(new ControlsScreen(this, this.minecraft.options));
        });

        y += SECTION_SPACING;
        y = addSectionTitle("Mouse Settings", "Mouse sensitivity and behavior", y);

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.sensitivity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.invertYMouse(), x, y, width);
        y = addOptionWidget(this.minecraft.options.touchscreen(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Movement", "Movement options", y);

        y = addOptionWidget(this.minecraft.options.autoJump(), x, y, width);

        return y;
    }

    private int createLanguageSettings(int x, int y, int width) {
        y = addSectionTitle("Language", "Select game language", y);

        y = addActionButton("Select Language...", x, y, width, btn -> {
            assert this.minecraft != null;
            this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()));
        });

        y += SECTION_SPACING;
        y = addSectionTitle("Font Settings", "Text rendering options", y);

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.forceUnicodeFont(), x, y, width);

        return y;
    }

    private int createChatSettings(int x, int y, int width) {
        assert this.minecraft != null;

        y = addSectionTitle("Chat Display", "Visibility and links", y);

        y = addOptionWidget(this.minecraft.options.chatVisibility(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatColors(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatLinks(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatLinksPrompt(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Appearance", "Visual customization", y);

        y = addOptionWidget(this.minecraft.options.chatOpacity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.textBackgroundOpacity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.backgroundForChatOnly(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatLineSpacing(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Dimensions", "Chat window size", y);

        y = addOptionWidget(this.minecraft.options.chatWidth(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatHeightFocused(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatHeightUnfocused(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Features", "Chat functionality", y);

        y = addOptionWidget(this.minecraft.options.chatDelay(), x, y, width);
        y = addOptionWidget(this.minecraft.options.narrator(), x, y, width);
        y = addOptionWidget(this.minecraft.options.autoSuggestions(), x, y, width);
        y = addOptionWidget(this.minecraft.options.hideMatchedNames(), x, y, width);
        y = addOptionWidget(this.minecraft.options.reducedDebugInfo(), x, y, width);
        y = addOptionWidget(this.minecraft.options.onlyShowSecureChat(), x, y, width);

        return y;
    }

    private int createResourcePacksSettings(int x, int y, int width) {
        y = addSectionTitle("Resource Packs", "Manage texture and asset packs", y);

        y = addActionButton("Open Resource Pack Folder...", x, y, width, btn -> {
            assert this.minecraft != null;
            this.minecraft.setScreen(new PackSelectionScreen(
                    this.minecraft.getResourcePackRepository(),
                    packRepository -> {
                        this.minecraft.options.updateResourcePacks(packRepository);
                        this.minecraft.setScreen(this);
                    },
                    this.minecraft.getResourcePackDirectory(),
                    Component.translatable("resourcePack.title")
            ));
        });

        return y;
    }

    private int createAccessibilitySettings(int x, int y, int width) {
        assert this.minecraft != null;

        y = addSectionTitle("Audio", "Narrator and subtitles", y);

        y = addOptionWidget(this.minecraft.options.narrator(), x, y, width);
        y = addOptionWidget(this.minecraft.options.showSubtitles(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Visual", "Display accessibility", y);

        y = addOptionWidget(this.minecraft.options.backgroundForChatOnly(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatOpacity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.textBackgroundOpacity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.hideLightningFlash(), x, y, width);
        y = addOptionWidget(this.minecraft.options.darkMojangStudiosBackground(), x, y, width);
        y = addOptionWidget(this.minecraft.options.hideSplashTexts(), x, y, width);
        y = addOptionWidget(this.minecraft.options.highContrast(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Controls", "Input accessibility", y);

        y = addOptionWidget(this.minecraft.options.autoJump(), x, y, width);
        y = addOptionWidget(this.minecraft.options.toggleCrouch(), x, y, width);
        y = addOptionWidget(this.minecraft.options.toggleSprint(), x, y, width);
        y = addOptionWidget(this.minecraft.options.narratorHotkey(), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Effects", "Motion and screen effects", y);

        y = addOptionWidget(this.minecraft.options.screenEffectScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.fovEffectScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.darknessEffectScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.damageTiltStrength(), x, y, width);

        return y;
    }

    private int createSkinSettings(int x, int y, int width) {
        y = addSectionTitle("Skin Layers", "Toggle visible skin parts", y);

        assert this.minecraft != null;

        for (PlayerModelPart modelPart : PlayerModelPart.values()) {
            CycleButton<Boolean> button = CycleButton.onOffBuilder(
                    this.minecraft.options.isModelPartEnabled(modelPart)
            ).create(
                    x, y, width, 20,
                    modelPart.getName(),
                    (cycleButton, enabled) -> this.minecraft.options.toggleModelPart(modelPart, enabled)
            );
            button.active = true;
            contentWidgets.add(button);
            y += optionHeight + OPTION_SPACING;
        }

        y += SECTION_SPACING;
        y = addSectionTitle("Player Model", "Main hand preference", y);

        y = addOptionWidget(this.minecraft.options.mainHand(), x, y, width);

        return y;
    }

    private int createSoundSettings(int x, int y, int width) {
        assert this.minecraft != null;

        y = addSectionTitle("Master Volume", "Overall audio control", y);

        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.MASTER), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Music & Ambience", "Background audio", y);

        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.MUSIC), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.RECORDS), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.AMBIENT), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Environment", "World sounds", y);

        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.WEATHER), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.BLOCKS), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Entities", "Creature and player sounds", y);

        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.HOSTILE), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.NEUTRAL), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.PLAYERS), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.VOICE), x, y, width);

        y += SECTION_SPACING;
        y = addSectionTitle("Audio Features", "Advanced audio settings", y);

        y = addOptionWidget(this.minecraft.options.showSubtitles(), x, y, width);
        y = addOptionWidget(this.minecraft.options.directionalAudio(), x, y, width);

        return y;
    }

    private int createOnlineSettings(int x, int y, int width) {
        y = addSectionTitle("Online Settings", "Multiplayer preferences", y);

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.realmsNotifications(), x, y, width);
        y = addOptionWidget(this.minecraft.options.allowServerListing(), x, y, width);

        return y;
    }

    private int addSectionTitle(String title, String subtitle, int y) {
        sectionHeaders.add(new SectionHeader(title, subtitle, y));
        return y + 40;
    }

    private int addOptionWidget(OptionInstance<?> option, int x, int y, int width) {
        assert this.minecraft != null;
        AbstractWidget widget = option.createButton(this.minecraft.options, x, y, width);
        widget.active = true;
        contentWidgets.add(widget);
        return y + optionHeight + OPTION_SPACING;
    }

    private int addActionButton(String text, int x, int y, int width, Button.OnPress onPress) {
        Button button = Button.builder(Component.literal(text), onPress)
                .bounds(x, y, width, 20)
                .build();
        button.active = true;
        contentWidgets.add(button);
        return y + optionHeight + OPTION_SPACING;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);

        renderSidebar(graphics, mouseX, mouseY, delta);
        renderHeader(graphics);
        renderContentArea(graphics, mouseX, mouseY, delta);

        for (AbstractWidget widget : contentWidgets) {
            widget.setY((int)(widget.getY() - contentScrollOffset));
        }

        graphics.enableScissor(contentAreaX, contentAreaY, this.width, this.height);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.disableScissor();

        for (AbstractWidget widget : contentWidgets) {
            widget.setY((int)(widget.getY() + contentScrollOffset));
        }
    }

    private void renderHeader(GuiGraphics graphics) {
        graphics.fill(sidebarWidth, 0, this.width, headerHeight, HEADER_BG);

        graphics.fill(sidebarWidth, headerHeight - 1, this.width, headerHeight, SIDEBAR_DIVIDER);

        if (selectedCategory != null) {
            int titleY = (headerHeight - this.font.lineHeight * 2 - 2) / 2;

            graphics.drawString(
                    this.font,
                    selectedCategory.name(),
                    sidebarWidth + contentPadding,
                    titleY,
                    SECTION_TITLE_COLOR,
                    false
            );

            graphics.drawString(
                    this.font,
                    selectedCategory.subtitle(),
                    sidebarWidth + contentPadding,
                    titleY + this.font.lineHeight + 2,
                    SECTION_SUBTITLE_COLOR,
                    false
            );
        }
    }

    private void renderSidebar(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, sidebarWidth, this.height, SIDEBAR_BG);

        graphics.fill(sidebarWidth - 1, 0, sidebarWidth, this.height, SIDEBAR_DIVIDER);

        graphics.fill(0, 0, sidebarWidth, headerHeight, HEADER_BG);
        graphics.fill(0, headerHeight - 1, sidebarWidth, headerHeight, SIDEBAR_DIVIDER);

        graphics.drawString(
                this.font,
                this.title,
                SIDEBAR_PADDING,
                (headerHeight - this.font.lineHeight) / 2,
                SECTION_TITLE_COLOR,
                false
        );

        int scissorY = headerHeight;
        int scissorHeight = this.height - headerHeight - buttonHeight - BUTTON_SPACING - (SIDEBAR_PADDING * 2);
        graphics.enableScissor(0, scissorY, sidebarWidth, scissorY + scissorHeight);

        graphics.pose().pushPose();
        graphics.pose().translate(0, -sidebarScrollOffset, 0);

        hoveredCategory = null;

        for (AbstractWidget button : sidebarButtons) {
            String buttonText = button.getMessage().getString();
            if (buttonText.equals(Component.translatable("gui.done").getString())) continue;

            boolean isSodiumSubButton = buttonText.startsWith("└──");

            boolean isHovered = mouseX < sidebarWidth &&
                    mouseY >= button.getY() - sidebarScrollOffset &&
                    mouseY < button.getY() + button.getHeight() - sidebarScrollOffset &&
                    mouseY >= scissorY && mouseY < scissorY + scissorHeight;

            boolean isSelected = false;

            if (!isSodiumSubButton) {
                for (OptionCategory cat : categories) {
                    if (cat.name().equals(buttonText)) {
                        if (isHovered) hoveredCategory = cat;
                        if (cat == selectedCategory) isSelected = true;
                        break;
                    }
                }
            }

            if (isSodiumSubButton) {
                if (isHovered) {
                    graphics.fill(
                            button.getX() - 2,
                            button.getY(),
                            button.getX() + button.getWidth() + 2,
                            button.getY() + button.getHeight(),
                            0x40FFFFFF
                    );
                }

                int lineX = button.getX() - 8;
                int lineY1 = button.getY() - 4;
                int lineY2 = button.getY() + (button.getHeight() / 2);
                graphics.fill(lineX, lineY1, lineX + 1, lineY2, 0xFF4A9EFF);
                graphics.fill(lineX, lineY2, button.getX(), lineY2 + 1, 0xFF4A9EFF);
            } else if (isSelected) {
                graphics.fill(
                        button.getX(),
                        button.getY(),
                        button.getX() + button.getWidth(),
                        button.getY() + button.getHeight(),
                        SELECTED_CATEGORY_BG
                );

                graphics.fill(
                        button.getX(),
                        button.getY(),
                        button.getX() + 3,
                        button.getY() + button.getHeight(),
                        ACCENT_COLOR
                );
            } else if (isHovered) {
                graphics.fill(
                        button.getX(),
                        button.getY(),
                        button.getX() + button.getWidth(),
                        button.getY() + button.getHeight(),
                        HOVER_CATEGORY_BG
                );
            }

            button.render(graphics, mouseX, (int)(mouseY + sidebarScrollOffset), delta);
        }

        graphics.pose().popPose();
        graphics.disableScissor();

        for (AbstractWidget button : sidebarButtons) {
            if (button.getMessage().getString().equals(Component.translatable("gui.done").getString())) {
                button.render(graphics, mouseX, mouseY, delta);
            }
        }

        if (sidebarTotalHeight > sidebarVisibleHeight) {
            drawScrollbar(graphics, sidebarWidth - 8, scissorY, scissorHeight,
                    sidebarTotalHeight, sidebarScrollOffset);
        }
    }

    private void renderContentArea(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (contentAreaWidth <= 0 || contentAreaHeight <= 0) return;

        graphics.fill(contentAreaX, contentAreaY, this.width, this.height, CONTENT_BG);

        graphics.enableScissor(contentAreaX, contentAreaY, this.width, this.height);

        graphics.pose().pushPose();
        graphics.pose().translate(0, -contentScrollOffset, 0);

        for (SectionHeader header : sectionHeaders) {
            int headerY = header.y;

            graphics.drawString(
                    this.font,
                    header.title,
                    contentAreaX + contentPadding,
                    headerY,
                    SECTION_TITLE_COLOR,
                    false
            );

            graphics.drawString(
                    this.font,
                    header.subtitle,
                    contentAreaX + contentPadding,
                    headerY + 12,
                    SECTION_SUBTITLE_COLOR,
                    false
            );

            graphics.fill(
                    contentAreaX + contentPadding,
                    headerY + 26,
                    contentAreaX + contentPadding + this.font.width(header.title),
                    headerY + 27,
                    0x40FFFFFF
            );
        }

        graphics.pose().popPose();
        graphics.disableScissor();

        if (contentTotalHeight > contentVisibleHeight) {
            int scrollbarX = this.width - 10;
            drawScrollbar(graphics, scrollbarX, contentAreaY + contentPadding,
                    contentVisibleHeight - (contentPadding * 2),
                    contentTotalHeight, contentScrollOffset);
        }
    }

    private void drawScrollbar(GuiGraphics graphics, int x, int yStart, int visibleHeight,
                               int totalHeight, double scrollOffset) {
        int scrollbarWidth = 4;

        float contentRatio = (float) visibleHeight / totalHeight;
        int thumbHeight = Math.max(30, (int) (visibleHeight * contentRatio));

        float scrollRatio = totalHeight > visibleHeight ?
                (float) scrollOffset / (totalHeight - visibleHeight) : 0;
        int thumbY = yStart + (int) ((visibleHeight - thumbHeight) * scrollRatio);

        graphics.fill(x, yStart, x + scrollbarWidth, yStart + visibleHeight, SCROLLBAR_TRACK);

        graphics.fill(
                x + 1,
                thumbY + 2,
                x + scrollbarWidth - 1,
                thumbY + thumbHeight - 2,
                SCROLLBAR_THUMB
        );
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double scrollAmount = scrollY * 30;

        if (mouseX < sidebarWidth) {
            int maxScroll = Math.max(0, sidebarTotalHeight - sidebarVisibleHeight);
            sidebarScrollOffset = Mth.clamp(sidebarScrollOffset - scrollAmount, 0, maxScroll);
        } else {
            int maxScroll = Math.max(0, contentTotalHeight - contentVisibleHeight);
            contentScrollOffset = Mth.clamp(contentScrollOffset - scrollAmount, 0, maxScroll);
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    private enum CategoryType {
        VIDEO, CONTROLS, LANGUAGE, CHAT, RESOURCE_PACKS,
        ACCESSIBILITY, SKIN, SOUNDS, ONLINE
    }

    private record OptionCategory(String name, String subtitle, CategoryType type, String id) {}

    private record SectionHeader(String title, String subtitle, int y) {}
}