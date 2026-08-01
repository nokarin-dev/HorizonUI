/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 *    - "Background Assets" refers to visual background files (static or animated) used by the Project, whether bundled or provided separately via external resource packs.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project, excluding Background Assets;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    The Project is an independent creation and is not affiliated with, endorsed by, or associated with any third-party game, company, or brand. Any external assets (including custom backgrounds) created or used by users are the sole responsibility of their respective creators.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This License remains in effect as long as You follow all terms stated herein. If You violate any part of this License — including but not limited to modifying or redistributing the Project without permission — Your right to use the Project will be considered terminated. You must then immediately stop using the Project and delete all copies in your possession. Continued use or public distribution of the Project after your rights have been terminated will be considered a violation of copyright law and may result in reporting or legal action. The Author reserves the right to take appropriate action if the License is violated.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" and "AS AVAILABLE" without warranty of any kind, either express or implied, including but not limited to the implied warranties of merchantability, fitness for a particular purpose, or non-infringement. The Author does not warrant that the Project will meet Your requirements, operate without interruption, or be free of errors.
 * <p>
 * 9. Limitation of Liability:
 *    In no event shall the Author be liable for any damages whatsoever (including, without limitation, direct, indirect, incidental, consequential, special, or exemplary damages, or damages for loss of profits, revenue, data, or use) arising out of or in connection with the Project or this Agreement, whether in an action of contract, tort (including negligence), strict liability, or otherwise, even if advised of the possibility of such damages.
 * <p>
 * 10. Governing Law:
 *    This Agreement shall be governed by and construed in accordance with the laws of Indonesia, without regard to its conflict of laws principles. Any legal action or proceeding arising under this Agreement will be brought exclusively in the federal or state courts located in Indonesia.
 * <p>
 * 11. Entire Agreement:
 *    This Agreement constitutes the entire agreement between You and the Author regarding the use of the Project and supersedes all prior and contemporaneous written or oral agreements between You and the Author.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right, at its sole discretion, to modify or replace this Agreement at any time. If a revision is material, the Author will provide at least 30 days' notice prior to any new terms taking effect. What constitutes a material change will be determined at the Author’s sole discretion.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You are allowed to use and display the Project (including in screenshots, videos, and livestreams) for content creation purposes such as YouTube videos, Twitch streams, or similar, as long as the content is not monetizing the Project directly (e.g., charging access to the mod or using the mod as the main revenue driver).
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official HorizonUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.horizonui.core.gui.widget;

import org.nokarin.horizonui.core.gui.button.ImageButton;
import org.nokarin.horizonui.core.gui.button.TextButton;
import org.nokarin.horizonui.core.gui.button.TextIconButton;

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
        if (inner instanceof TextButton) {
            ((TextButton) inner).setExternalOpacity(opacity);
        } else if (inner instanceof ImageButton) {
            ((ImageButton) inner).setExternalOpacity(opacity);
        } else if (inner instanceof TextIconButton) {
            ((TextIconButton) inner).setExternalOpacity(opacity);
        } else if (inner instanceof VersionInfoWidget) {
            ((VersionInfoWidget) inner).setExternalOpacity(opacity);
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
