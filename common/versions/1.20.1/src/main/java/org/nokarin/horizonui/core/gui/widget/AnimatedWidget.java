/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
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
            inner.render(graphics, mouseX, mouseY, delta);
        }
    }

    private void updateAnimation(float delta) {
        float speed = delta * 0.1f;

        switch (state) {
            case ANIMATING_IN -> {
                opacity = Math.min(opacity + speed, 1.0f);

                offsetX *= SLIDE_DECAY;
                offsetY *= SLIDE_DECAY;

                if (Math.abs(offsetX) < OFFSET_THRESHOLD) offsetX = 0f;
                if (Math.abs(offsetY) < OFFSET_THRESHOLD) offsetY = 0f;

                if (opacity >= 1.0f && offsetX == 0f && offsetY == 0f) {
                    state = AnimationState.COMPLETED_IN;
                }
            }
            case ANIMATING_OUT -> {
                opacity = Math.max(opacity - speed, 0f);

                switch (direction) {
                    case LEFT -> offsetX -= SLIDE_OUT_SPEED;
                    case RIGHT -> offsetX += SLIDE_OUT_SPEED;
                    case TOP -> offsetY -= SLIDE_OUT_SPEED;
                    case BOTTOM -> offsetY += SLIDE_OUT_SPEED;
                }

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
