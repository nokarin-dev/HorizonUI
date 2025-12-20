/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the NekoUI project.
 * <p>
 * ---
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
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
 *    NekoUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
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
 * 14. Contributor Exception
 *    This section applies only to the repository "NekoUI-Resources".
 * <p>
 *    a. You may contribute original assets to the `assets/` folder, such as translation files or UI variants.
 *    b. All contributions must be:
 *       - Free of third-party rights
 *       - Non-commercial
 *       - Compatible with the format and structure of the repository
 *    c. By submitting content, You agree that:
 *       - The Author has the right to use, modify, and publish your work as part of the Project
 *       - No compensation is owed beyond optional credit
 *    d. This section does **not** apply to the main NekoUI codebase or other repositories.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.core.gui.widget;

import org.nokarin.nekoui.core.gui.button.ImageButton;
import org.nokarin.nekoui.core.gui.button.TextButton;
import org.nokarin.nekoui.core.gui.button.TextIconButton;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;

import org.jetbrains.annotations.NotNull;

public class AnimatedWidget extends AbstractWidget {
    private final AbstractWidget inner;

    public float opacity = 0f;
    private float offsetX = 0f;
    private float offsetY= 0f;
    private AnimationState state;
    private final Direction direction;
    private boolean cleanModeIgnore = false;

    private static final float OPACITY_THRESHOLD = 0.01f;
    private static final float OFFSET_THRESHOLD = 0.5f;
    private static final float SLIDE_DECAY = 0.85f;
    private static final float SLIDE_OUT_SPEED = 1.5f;
    private static final float INITIAL_OFFSET = 30f;

    private float lastOpacity = 0f;

    public enum Direction {
        LEFT(-INITIAL_OFFSET, 0f),
        RIGHT(INITIAL_OFFSET, 0f),
        TOP(0f, -INITIAL_OFFSET),
        BOTTOM(0f, INITIAL_OFFSET);

        public final float offsetX;
        public final float offsetY;

        Direction(float offsetX, float offsetY) {
            this.offsetX = offsetX;
            this.offsetY = offsetY;
        }
    }

    private enum AnimationState {
        IDLE,
        ANIMATING_IN,
        ANIMATING_OUT,
        COMPLETED_IN,
        COMPLETED_OUT
    }

    public AnimatedWidget(AbstractWidget inner, Direction direction) {
        super(inner.getX(), inner.getY(), inner.getWidth(), inner.getHeight(), inner.getMessage());
        this.inner = inner;
        this.direction = direction;
        this.offsetX = direction.offsetX;
        this.offsetY = direction.offsetY;

        this.state = AnimationState.ANIMATING_IN;
        this.inner.active = true;
    }

    public AnimatedWidget cleanModeIgnore(boolean ignore) {
        this.cleanModeIgnore = ignore;
        return this;
    }

    public AnimatedWidget cleanModeIgnore() {
        return cleanModeIgnore(true);
    }

    public boolean isCleanModeIgnored() {
        return cleanModeIgnore;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (opacity <= OPACITY_THRESHOLD && state == AnimationState.COMPLETED_OUT) {
            return;
        }

        updateAnimation(delta);

        if (Math.abs(opacity - lastOpacity) > OPACITY_THRESHOLD) {
            updateInnerOpacity();
            lastOpacity = opacity;
        }

        if (opacity <= OPACITY_THRESHOLD) {
            return;
        }

        boolean hasOffset = Math.abs(offsetX) > OFFSET_THRESHOLD || Math.abs(offsetY) > OFFSET_THRESHOLD;

        if (hasOffset) {
            graphics.pose().pushPose();
            graphics.pose().translate(offsetX, offsetY, 0);
            inner.render(graphics, mouseX, mouseY, delta);
            graphics.pose().popPose();
        } else {
            // Direct rendering without transformation overhead
            inner.render(graphics, mouseX, mouseY, delta);
        }
    }

    private void updateAnimation(float delta) {
        float speed = delta * 0.1f;

        switch (state) {
            case ANIMATING_IN -> {
                // Update opacity
                opacity = Math.min(opacity + speed, 1.0f);

                // Update offset with decay
                offsetX *= SLIDE_DECAY;
                offsetY *= SLIDE_DECAY;

                // Snap to zero if close enough
                if (Math.abs(offsetX) < OFFSET_THRESHOLD) offsetX = 0f;
                if (Math.abs(offsetY) < OFFSET_THRESHOLD) offsetY = 0f;

                // Check if animation completed
                if (opacity >= 1.0f && offsetX == 0f && offsetY == 0f) {
                    state = AnimationState.COMPLETED_IN;
                }
            }
            case ANIMATING_OUT -> {
                // Update opacity
                opacity = Math.max(opacity - speed, 0f);

                // Slide out in direction
                switch (direction) {
                    case LEFT -> offsetX -= SLIDE_OUT_SPEED;
                    case RIGHT -> offsetX += SLIDE_OUT_SPEED;
                    case TOP -> offsetY -= SLIDE_OUT_SPEED;
                    case BOTTOM -> offsetY += SLIDE_OUT_SPEED;
                }

                // Check if animation completed
                if (opacity <= OPACITY_THRESHOLD) {
                    state = AnimationState.COMPLETED_OUT;
                    opacity = 0f;
                }
            }
            default -> { }
        }
    }

    private void updateInnerOpacity() {
        switch (inner) {
            case TextButton textButton -> textButton.setExternalOpacity(opacity);
            case ImageButton imageButton -> imageButton.setExternalOpacity(opacity);
            case TextIconButton textIconButton -> textIconButton.setExternalOpacity(opacity);
            case VersionInfoWidget versionInfoWidget -> versionInfoWidget.setExternalOpacity(opacity);
            default -> { }
        }
    }

    public void slideOut() {
        if (cleanModeIgnore) {
            return;
        }

        if (state != AnimationState.ANIMATING_OUT && state != AnimationState.COMPLETED_OUT) {
            state = AnimationState.ANIMATING_OUT;
            inner.active = false;
        }
    }

    public void slideOut(boolean bypassIgnore) {
        if (!bypassIgnore && cleanModeIgnore) {
            return;
        }

        if (state != AnimationState.ANIMATING_OUT && state != AnimationState.COMPLETED_OUT) {
            state = AnimationState.ANIMATING_OUT;
            inner.active = false;
        }
    }

    public void slideIn() {
        if (state != AnimationState.ANIMATING_IN) {
            state = AnimationState.ANIMATING_IN;
            offsetX = direction.offsetX;
            offsetY = direction.offsetY;
            opacity = 0f;
            inner.active = true;
        }
    }

    public boolean isAnimating() {
        return state == AnimationState.ANIMATING_IN || state == AnimationState.ANIMATING_OUT;
    }

    public boolean isFullyVisible() {
        return state == AnimationState.COMPLETED_IN;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!inner.active || opacity <= OPACITY_THRESHOLD) return false;

        double adjustedX = mouseX - offsetX;
        double adjustedY = mouseY - offsetY;

        return inner.mouseClicked(adjustedX, adjustedY, button);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        if (opacity <= OPACITY_THRESHOLD) return false;

        double adjustedX = mouseX - offsetX;
        double adjustedY = mouseY - offsetY;

        return inner.isMouseOver(adjustedX, adjustedY);
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) {
        if (opacity > OPACITY_THRESHOLD && inner.active) {
            inner.updateNarration(narrationElementOutput);
        }
    }

    public void reset() {
        state = AnimationState.IDLE;
        opacity = 0f;
        offsetX = direction.offsetX;
        offsetY = direction.offsetY;
        inner.active = false;
    }

    public float getOpacity() {
        return opacity;
    }

    public AbstractWidget getInnerWidget() {
        return inner;
    }
}
