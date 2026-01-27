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
import org.nokarin.horizonui.core.gui.layout.FlexLayout;
import org.nokarin.horizonui.core.gui.layout.Spacing;
import org.nokarin.horizonui.core.gui.layout.UIAnchor;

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

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class OptionsScreen extends Screen {
    private static final int SIDEBAR_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 15;
    private static final int BUTTON_SPACING = 10;
    private static final int SIDEBAR_PADDING = 10;
    private static final int CONTENT_PADDING = 20;
    private static final int OPTION_HEIGHT = 25;
    private static final int OPTION_SPACING = 5;

    private final Screen parent;
    private final List<OptionCategory> categories = new ArrayList<>();
    private OptionCategory selectedCategory;

    // Content area
    private int contentAreaX;
    private int contentAreaY;
    private int contentAreaWidth;
    private int contentAreaHeight;

    // Sidebar Scrolling
    private double sidebarScrollOffset = 0;
    private double sidebarTargetScrollOffset = 0;
    private int sidebarTotalHeight = 0;
    private int sidebarVisibleHeight = 0;

    // Content scrolling
    private double contentScrollOffset = 0;
    private double contentTargetScrollOffset = 0;
    private int contentTotalHeight = 0;
    private int contentVisibleHeight = 0;

    // Widgets
    private final List<AbstractWidget> sidebarButtons = new ArrayList<>();
    private final List<AbstractWidget> contentWidgets = new ArrayList<>();

    public OptionsScreen(Screen parent) {
        super(Component.literal("Options"));
        this.parent = parent;
        initializeCategories();
    }

    private void initializeCategories() {
        categories.add(new OptionCategory("Video Settings", CategoryType.VIDEO));
        categories.add(new OptionCategory("Controls", CategoryType.CONTROLS));
        categories.add(new OptionCategory("Language", CategoryType.LANGUAGE));
        categories.add(new OptionCategory("Chat Settings", CategoryType.CHAT));
        categories.add(new OptionCategory("Resource Packs", CategoryType.RESOURCE_PACKS));
        categories.add(new OptionCategory("Accessibility", CategoryType.ACCESSIBILITY));
        categories.add(new OptionCategory("Skin Customization", CategoryType.SKIN));
        categories.add(new OptionCategory("Music & Sounds", CategoryType.SOUNDS));
        categories.add(new OptionCategory("Online Settings", CategoryType.ONLINE));

        selectedCategory = categories.getFirst();
    }


    @Override
    protected void init() {
        super.init();

        contentAreaX = SIDEBAR_WIDTH;
        contentAreaY = 0;
        contentAreaWidth = this.width - SIDEBAR_WIDTH;
        contentAreaHeight = this.height;

        initSidebar();
        loadCategoryContent(selectedCategory);
    }

    private void initSidebar() {
        sidebarButtons.clear();
        sidebarVisibleHeight = this.height - (SIDEBAR_PADDING * 2);

        FlexLayout sidebarLayout = new FlexLayout(
                FlexLayout.Direction.COLUMN,
                UIAnchor.TOP_LEFT,
                BUTTON_SPACING
        ).padding(Spacing.all(SIDEBAR_PADDING));

        for (OptionCategory category : categories) {
            TextButton button = new TextButton(
                    0, 0,
                    SIDEBAR_WIDTH - (SIDEBAR_PADDING * 2),
                    BUTTON_HEIGHT,
                    Component.literal(category.name()),
                    btn -> selectCategory(category),
                    TextButton.TextAlign.LEFT
            );
            sidebarLayout.add(button);
            sidebarButtons.add(button);
        }

        // Back Button
        TextButton backButton = new TextButton(
                UIAnchor.BOTTOM_LEFT.resolveX(this.width, SIDEBAR_WIDTH - (SIDEBAR_PADDING * 2)),
                UIAnchor.BOTTOM_LEFT.resolveY(this.height, BUTTON_HEIGHT),
                SIDEBAR_WIDTH - (SIDEBAR_PADDING * 2),
                BUTTON_HEIGHT,
                Component.literal("Back"),
                btn -> {
                    assert this.minecraft != null;
                    this.minecraft.setScreen(parent);
                },
                TextButton.TextAlign.LEFT
        );
        sidebarButtons.add(backButton);

        List<AbstractWidget> layoutWidgets = sidebarLayout.build(SIDEBAR_WIDTH, this.height);

        if (!layoutWidgets.isEmpty()) {
            AbstractWidget lastButton = layoutWidgets.getLast();
            sidebarTotalHeight = lastButton.getY() + lastButton.getHeight() + SIDEBAR_PADDING;
        }
    }

    private void selectCategory(OptionCategory category) {
        this.selectedCategory = category;
        contentScrollOffset = 0;
        contentTargetScrollOffset = 0;
        loadCategoryContent(category);
    }

    private void loadCategoryContent(OptionCategory category) {
        contentWidgets.clear();
        contentVisibleHeight = this.height - (CONTENT_PADDING * 2);

        assert this.minecraft != null;
        int yPos = CONTENT_PADDING;
        int xPos = CONTENT_PADDING;
        int widgetWidth = contentAreaWidth - (CONTENT_PADDING * 2);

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

        contentTotalHeight = yPos + CONTENT_PADDING;
    }

    // Category Content
    private int createVideoSettings(int x, int y, int width) {
        assert this.minecraft != null;

        y = addCategoryTitle("Video Settings", x, y, width);

        OptionInstance<?>[] videoOptions = new OptionInstance<?>[]{
                this.minecraft.options.graphicsMode(),
                this.minecraft.options.renderDistance(),
                this.minecraft.options.prioritizeChunkUpdates(),
                this.minecraft.options.simulationDistance(),
                this.minecraft.options.ambientOcclusion(),
                this.minecraft.options.framerateLimit(),
                this.minecraft.options.enableVsync(),
                this.minecraft.options.bobView(),
                this.minecraft.options.guiScale(),
                this.minecraft.options.attackIndicator(),
                this.minecraft.options.gamma(),
                this.minecraft.options.cloudStatus(),
                this.minecraft.options.fullscreen(),
                this.minecraft.options.particles(),
                this.minecraft.options.mipmapLevels(),
                this.minecraft.options.entityShadows(),
                this.minecraft.options.screenEffectScale(),
                this.minecraft.options.entityDistanceScaling(),
                this.minecraft.options.fovEffectScale(),
                this.minecraft.options.showAutosaveIndicator(),
                this.minecraft.options.glintSpeed(),
                this.minecraft.options.glintStrength(),
        };

        for (OptionInstance<?> option : videoOptions) {
            y = addOptionWidget(option, x, y, width);
        }

        return y;
    }

    private int createControlsSettings(int x, int y, int width) {
        y = addCategoryTitle("Controls", x, y, width);

        y = addActionButton("Configure Controls...", x, y, width, btn -> {
            assert this.minecraft != null;
            this.minecraft.setScreen(new ControlsScreen(this, this.minecraft.options));
        });

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.sensitivity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.invertYMouse(), x, y, width);
        y = addOptionWidget(this.minecraft.options.touchscreen(), x, y, width);
        y = addOptionWidget(this.minecraft.options.autoJump(), x, y, width);

        return y;
    }

    private int createLanguageSettings(int x, int y, int width) {
        y = addCategoryTitle("Language", x, y, width);

        y = addActionButton("Select Language...", x, y, width, btn -> {
            assert this.minecraft != null;
            this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()));
        });

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.forceUnicodeFont(), x, y, width);

        return y;
    }

    private int createChatSettings(int x, int y, int width) {
        y = addCategoryTitle("Chat Settings", x, y, width);

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.chatVisibility(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatColors(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatLinks(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatLinksPrompt(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatOpacity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.textBackgroundOpacity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.backgroundForChatOnly(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatLineSpacing(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatDelay(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatWidth(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatHeightFocused(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatHeightUnfocused(), x, y, width);
        y = addOptionWidget(this.minecraft.options.narrator(), x, y, width);
        y = addOptionWidget(this.minecraft.options.autoSuggestions(), x, y, width);
        y = addOptionWidget(this.minecraft.options.hideMatchedNames(), x, y, width);
        y = addOptionWidget(this.minecraft.options.reducedDebugInfo(), x, y, width);
        y = addOptionWidget(this.minecraft.options.onlyShowSecureChat(), x, y, width);

        return y;
    }

    private int createResourcePacksSettings(int x, int y, int width) {
        y = addCategoryTitle("Resource Packs", x, y, width);

        y = addActionButton("Open Resource Pack Folder...", x, y, width, btn -> {
            assert this.minecraft != null;
            this.minecraft.setScreen(new PackSelectionScreen(this.minecraft.getResourcePackRepository(),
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
        y = addCategoryTitle("Accessibility", x, y, width);

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.narrator(), x, y, width);
        y = addOptionWidget(this.minecraft.options.showSubtitles(), x, y, width);
        y = addOptionWidget(this.minecraft.options.backgroundForChatOnly(), x, y, width);
        y = addOptionWidget(this.minecraft.options.chatOpacity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.textBackgroundOpacity(), x, y, width);
        y = addOptionWidget(this.minecraft.options.hideLightningFlash(), x, y, width);
        y = addOptionWidget(this.minecraft.options.darkMojangStudiosBackground(), x, y, width);
        y = addOptionWidget(this.minecraft.options.hideSplashTexts(), x, y, width);
        y = addOptionWidget(this.minecraft.options.autoJump(), x, y, width);
        y = addOptionWidget(this.minecraft.options.toggleCrouch(), x, y, width);
        y = addOptionWidget(this.minecraft.options.toggleSprint(), x, y, width);
        y = addOptionWidget(this.minecraft.options.screenEffectScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.fovEffectScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.darknessEffectScale(), x, y, width);
        y = addOptionWidget(this.minecraft.options.damageTiltStrength(), x, y, width);
        y = addOptionWidget(this.minecraft.options.highContrast(), x, y, width);
        y = addOptionWidget(this.minecraft.options.narratorHotkey(), x, y, width);

        return y;
    }

    private int createSkinSettings(int x, int y, int width) {
        y = addCategoryTitle("Skin Customization", x, y, width);

        assert this.minecraft != null;

        for (PlayerModelPart modelPart : PlayerModelPart.values()) {
            CycleButton<Boolean> button = CycleButton.onOffBuilder(this.minecraft.options.isModelPartEnabled(modelPart)).create(
                    x, y, width, 20,
                    modelPart.getName(),
                    (cycleButton, enabled) -> this.minecraft.options.toggleModelPart(modelPart, enabled)
            );
            button.active = true;
            contentWidgets.add(button);
            y += OPTION_HEIGHT + OPTION_SPACING;
        }

        y = addOptionWidget(this.minecraft.options.mainHand(), x, y, width);

        return y;
    }

    private int createSoundSettings(int x, int y, int width) {
        y = addCategoryTitle("Music & Sounds", x, y, width);

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.MASTER), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.MUSIC), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.WEATHER), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.RECORDS), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.BLOCKS), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.HOSTILE), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.NEUTRAL), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.PLAYERS), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.AMBIENT), x, y, width);
        y = addOptionWidget(this.minecraft.options.getSoundSourceOptionInstance(SoundSource.VOICE), x, y, width);
        y = addOptionWidget(this.minecraft.options.showSubtitles(), x, y, width);
        y = addOptionWidget(this.minecraft.options.directionalAudio(), x, y, width);

        return y;
    }

    private int createOnlineSettings(int x, int y, int width) {
        y = addCategoryTitle("Online Settings", x, y, width);

        assert this.minecraft != null;
        y = addOptionWidget(this.minecraft.options.realmsNotifications(), x, y, width);
        y = addOptionWidget(this.minecraft.options.allowServerListing(), x, y, width);

        return y;
    }

    // Widget Helpers
    private int addCategoryTitle(String title, int x, int y, int width) {
        return y + 30;
    }

    private int addOptionWidget(OptionInstance<?> option, int x, int y, int width) {
        assert this.minecraft != null;
        AbstractWidget widget = option.createButton(this.minecraft.options, x, y, width);
        widget.active = true;
        contentWidgets.add(widget);
        return y + OPTION_HEIGHT + OPTION_SPACING;
    }

    private int addActionButton(String text, int x, int y, int width, Button.OnPress onPress) {
        Button button = Button.builder(Component.literal(text), onPress)
                .bounds(x, y, width, 20)
                .build();
        button.active = true;
        contentWidgets.add(button);
        return y + OPTION_HEIGHT + OPTION_SPACING;
    }

    // Rendering
    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);

        sidebarScrollOffset += (sidebarTargetScrollOffset - sidebarScrollOffset) * 0.3;
        contentScrollOffset += (contentTargetScrollOffset - contentScrollOffset) * 0.3;

        renderSidebar(graphics, mouseX, mouseY, delta);
        renderContentArea(graphics, mouseX, mouseY, delta);
    }

    private void renderSidebar(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, SIDEBAR_WIDTH, this.height, 0xAA000000);

        graphics.fill(SIDEBAR_WIDTH, 0, SIDEBAR_WIDTH + 2, this.height, 0xFF444444);

        graphics.enableScissor(0, SIDEBAR_PADDING, SIDEBAR_WIDTH, this.height - SIDEBAR_PADDING);

        graphics.pose().pushPose();
        graphics.pose().translate(0, -sidebarScrollOffset, 0);

        double adjustedMouseY = mouseY + sidebarScrollOffset;

        for (AbstractWidget button : sidebarButtons) {
            // Highlight selected category
            if (button.getMessage().getString().equals(selectedCategory.name())) {
                graphics.fill(
                        button.getX() - 2,
                        button.getY() - 2,
                        button.getX() + button.getWidth() + 2,
                        button.getY() + button.getHeight() + 2,
                        0x8800AAFF
                );
            }
            button.render(graphics, mouseX, (int) adjustedMouseY, delta);
        }

        graphics.pose().popPose();
        graphics.disableScissor();

        if (sidebarTotalHeight > sidebarVisibleHeight) {
            drawScrollbar(graphics, SIDEBAR_WIDTH - 6, SIDEBAR_PADDING,
                    sidebarVisibleHeight, sidebarTotalHeight, sidebarScrollOffset);
        }
    }

    private void renderContentArea(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (contentAreaWidth <= 0 || contentAreaHeight <= 0) {
            return;
        }

        graphics.enableScissor(
                contentAreaX,
                contentAreaY,
                contentAreaX + contentAreaWidth,
                contentAreaY + contentAreaHeight
        );

        graphics.pose().pushPose();
        graphics.pose().translate(contentAreaX, contentAreaY - contentScrollOffset, 0);

        if (selectedCategory != null) {
            graphics.drawString(
                    this.font,
                    selectedCategory.name(),
                    CONTENT_PADDING,
                    CONTENT_PADDING,
                    0xFFFFFF
            );
        }

        double adjustedMouseX = mouseX - contentAreaX;
        double adjustedMouseY = mouseY - contentAreaY + contentScrollOffset;

        for (AbstractWidget widget : contentWidgets) {
            if (widget != null) {
                widget.render(graphics, (int) adjustedMouseX, (int) adjustedMouseY, delta);
            }
        }

        graphics.pose().popPose();
        graphics.disableScissor();

        if (contentTotalHeight > contentVisibleHeight) {
            int scrollbarX = contentAreaX + contentAreaWidth - 10;
            drawScrollbar(graphics, scrollbarX, CONTENT_PADDING,
                    contentVisibleHeight, contentTotalHeight, contentScrollOffset);
        }
    }

    private void drawScrollbar(GuiGraphics graphics, int x, int yStart, int visibleHeight, int totalHeight, double scrollOffset) {
        int scrollbarWidth = 4;

        float contentRatio = (float) visibleHeight / totalHeight;
        int thumbHeight = Math.max(20, (int) (visibleHeight * contentRatio));

        float scrollRatio = (float) scrollOffset / (totalHeight - visibleHeight);
        int thumbY = yStart + (int) ((visibleHeight - thumbHeight) * scrollRatio);

        graphics.fill(x, yStart, x + scrollbarWidth, yStart + visibleHeight, 0x40FFFFFF);

        graphics.fill(x, thumbY, x + scrollbarWidth, thumbY + thumbHeight, 0xAAFFFFFF);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxScroll;
        if (mouseX < SIDEBAR_WIDTH) {
            maxScroll = Math.max(0, sidebarTotalHeight - sidebarVisibleHeight);
            sidebarTargetScrollOffset = Math.max(0, Math.min(maxScroll, sidebarTargetScrollOffset - scrollY * 20));
        } else {
            maxScroll = Math.max(0, contentTotalHeight - contentVisibleHeight);
            contentTargetScrollOffset = Math.max(0, Math.min(maxScroll, contentTargetScrollOffset - scrollY * 20));
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX < SIDEBAR_WIDTH) {
            double adjustedY = mouseY + sidebarScrollOffset;
            for (AbstractWidget widget : sidebarButtons) {
                if (widget.isMouseOver(mouseX, adjustedY)) {
                    return widget.mouseClicked(mouseX, adjustedY, button);
                }
            }
        } else {
            double adjustedX = mouseX - contentAreaX;
            double adjustedY = mouseY - contentAreaY + contentScrollOffset;

            for (AbstractWidget widget : contentWidgets) {
                if (widget.isMouseOver(adjustedX, adjustedY)) {
                    widget.mouseClicked(adjustedX, adjustedY, button);
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        double adjustedX = mouseX - contentAreaX;
        double adjustedY = mouseY - contentAreaY + contentScrollOffset;

        for (AbstractWidget widget : contentWidgets) {
            if (widget.mouseDragged(adjustedX, adjustedY, button, dragX, dragY)) {
                return true;
            }
        }

        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        double adjustedX = mouseX - contentAreaX;
        double adjustedY = mouseY - contentAreaY + contentScrollOffset;

        for (AbstractWidget widget : contentWidgets) {
            if (widget.mouseReleased(adjustedX, adjustedY, button)) {
                return true;
            }
        }

        return super.mouseReleased(mouseX, mouseY, button);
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

    private record OptionCategory(String name, CategoryType type) { }
}
