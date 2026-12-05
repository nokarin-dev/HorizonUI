/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public final class McCompat {
    private McCompat() {}

    public static void setPixel(NativeImage img, int x, int y, int color) {
        img.setPixel(x, y, color);
    }

    public static int getPixel(NativeImage img, int x, int y) {
        return img.getPixel(x, y);
    }

    public static void blitTexture(GuiGraphicsExtractor g, Identifier tex,
                                   int x, int y, int dw, int dh, int tw, int th) {
        g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, 0f, 0f, dw, dh, tw, th, tw, th);
    }

    public static void enableBlend() { }
    public static void disableBlend() { }
    public static void defaultBlendFunc() { }
    public static void setShaderColor(float r, float g, float b, float a) { }

    public static void enablePositionColorShader() { }

    public static void runOnRenderThread(Runnable task) {
        if (RenderSystem.isOnRenderThread()) {
            task.run();
        } else {
            Minecraft.getInstance().execute(task);
        }
    }

    public static DynamicTexture createDynamicTexture(NativeImage img) {
        return new DynamicTexture(() -> "horizonui/dynamic", img);
    }

    public static DynamicTexture createDynamicTexture(Supplier<String> name, NativeImage img) {
        return new DynamicTexture(name, img);
    }

    public static void posePush(GuiGraphicsExtractor g) { g.pose().pushMatrix(); }
    public static void posePop(GuiGraphicsExtractor g) { g.pose().popMatrix(); }
    public static void poseTranslate(GuiGraphicsExtractor g, float x, float y, float z) { g.pose().translate(x, y); }
    public static void poseScale(GuiGraphicsExtractor g, float x, float y, float z) { g.pose().scale(x, y); }

    public static void sendPlayerMessage(LocalPlayer player, Component text) {
        player.sendOverlayMessage(text);
    }

    public static void sendSourceMessage(CommandSourceStack source, Component text) {
        source.sendSystemMessage(text);
    }

    public static String mcVersionName() {
        return SharedConstants.getCurrentVersion().name();
    }

    public static void renderTooltip(GuiGraphicsExtractor g, Font font, List<Component> lines, int x, int y) {
        g.setComponentTooltipForNextFrame(font, lines, x, y);
    }

    private static MouseButtonEvent mouseEvent(double mx, double my, int btn) {
        return new MouseButtonEvent(mx, my, new MouseButtonInfo(btn, 0));
    }

    public static boolean screenMouseClicked(Screen screen, double mx, double my, int btn) {
        return screen.mouseClicked(mouseEvent(mx, my, btn), false);
    }

    public static boolean screenMouseReleased(Screen screen, double mx, double my, int btn) {
        return screen.mouseReleased(mouseEvent(mx, my, btn));
    }

    public static boolean screenMouseDragged(Screen screen, double mx, double my, int btn, double dx, double dy) {
        return screen.mouseDragged(mouseEvent(mx, my, btn), dx, dy);
    }

    public static boolean screenKeyPressed(Screen screen, int key, int scan, int mods) {
        return screen.keyPressed(new KeyEvent(key, scan, mods));
    }

    public static boolean widgetMouseClicked(AbstractWidget widget, double mx, double my, int btn) {
        return widget.mouseClicked(mouseEvent(mx, my, btn), false);
    }

    public static void hideDebugOverlay(Minecraft mc) { }

    public static UUID gameProfileId(com.mojang.authlib.GameProfile profile) {
        return profile.id();
    }

    public static String gameProfileName(com.mojang.authlib.GameProfile profile) {
        return profile.name();
    }
}
