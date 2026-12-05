/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.widget;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import org.nokarin.horizonui.utils.McCompat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.nokarin.horizonui.utils.GfxBlit;

import java.util.List;

public class ImageWidget extends AbstractWidget {
    private final Identifier texture;
    private final int iconWidth;
    private final int iconHeight;
    private final List<Component> tooltip;
    private float externalOpacity = 1.0f;

    public ImageWidget(int x, int y, int width, int height, Identifier texture, List<Component> tooltip) {
        super(x, y, width, height, Component.empty());
        this.texture = texture;
        this.iconWidth = width;
        this.iconHeight = height;
        this.tooltip = tooltip;
        this.active = false;
    }

    public ImageWidget(int x, int y, int width, int height, Identifier texture, Component tooltip) {
        this(x, y, width, height, texture, List.of(tooltip));
    }

    public ImageWidget(int x, int y, int width, int height, Identifier texture) {
        this(x, y, width, height, texture, Component.empty());
    }

    @Override
    protected void extractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if(this.visible) {
            McCompat.enableBlend();
            McCompat.defaultBlendFunc();
            McCompat.setShaderColor(1.0F, 1.0F, 1.0F, externalOpacity);

            GfxBlit.blitRegion(graphics, this.texture, this.getX(), this.getY(),
                    this.width, this.height, this.iconWidth, this.iconHeight);

            McCompat.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            McCompat.disableBlend();

            if (this.isHoveredOrFocused() && tooltip != null && !tooltip.isEmpty()) {
                McCompat.renderTooltip(graphics, Minecraft.getInstance().font, tooltip, mouseX, mouseY);
            }
        }
    }

    @Override
  public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
    double mouseX = event.x();
    double mouseY = event.y();
    int button = event.button();

        return false;
    }

    @Override
    public void playDownSound(@NotNull SoundManager soundManager) { }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) {
        if (tooltip != null && !tooltip.isEmpty()) {
            narrationElementOutput.add(net.minecraft.client.gui.narration.NarratedElementType.HINT, tooltip.getFirst());
        }
    }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}
