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
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public final class McCompat {
    private McCompat() {}

    public static void setPixel(NativeImage img, int x, int y, int color) {
        img.setPixelRGBA(x, y, argbToAbgr(color));
    }

    public static int getPixel(NativeImage img, int x, int y) {
        return abgrToArgb(img.getPixelRGBA(x, y));
    }

    private static int argbToAbgr(int c) {
        return (c & 0xFF00FF00) | ((c & 0xFF) << 16) | ((c >> 16) & 0xFF);
    }

    private static int abgrToArgb(int c) {
        return argbToAbgr(c);
    }

    public static void blitTexture(GuiGraphics g, ResourceLocation tex,
                                   int x, int y, int dw, int dh, int tw, int th) {
        g.blit(tex, x, y, dw, dh, 0.0F, 0.0F, tw, th, tw, th);
    }

    public static void enableBlend() {
        RenderSystem.enableBlend();
    }

    public static void disableBlend() {
        RenderSystem.disableBlend();
    }

    public static void defaultBlendFunc() {
        RenderSystem.defaultBlendFunc();
    }

    public static void setShaderColor(float r, float g, float b, float a) {
        RenderSystem.setShaderColor(r, g, b, a);
    }

    public static void enablePositionColorShader() {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
    }

    public static void runOnRenderThread(Runnable task) {
        if (RenderSystem.isOnRenderThread()) {
            task.run();
        } else {
            Minecraft.getInstance().execute(task);
        }
    }

    public static DynamicTexture createDynamicTexture(NativeImage img) {
        return new DynamicTexture(img);
    }

    public static DynamicTexture createDynamicTexture(Supplier<String> name, NativeImage img) {
        return new DynamicTexture(img);
    }

    public static void posePush(GuiGraphics g) {
        g.pose().pushPose();
    }

    public static void posePop(GuiGraphics g) {
        g.pose().popPose();
    }

    public static void poseTranslate(GuiGraphics g, float x, float y, float z) {
        g.pose().translate(x, y, z);
    }

    public static void poseScale(GuiGraphics g, float x, float y, float z) {
        g.pose().scale(x, y, z);
    }

    public static void sendPlayerMessage(LocalPlayer player, Component text) {
        player.sendSystemMessage(text);
    }

    public static void sendSourceMessage(CommandSourceStack source, Component text) {
        source.sendSystemMessage(text);
    }

    public static String mcVersionName() {
        return SharedConstants.getCurrentVersion().getName();
    }


    public static void renderTooltip(GuiGraphics g, Font font, List<Component> lines, int x, int y) {
        g.renderComponentTooltip(font, lines, x, y);
    }

    public static boolean screenMouseClicked(Screen screen, double mx, double my, int btn) {
        return screen.mouseClicked(mx, my, btn);
    }

    public static boolean screenMouseReleased(Screen screen, double mx, double my, int btn) {
        return screen.mouseReleased(mx, my, btn);
    }

    public static boolean screenMouseDragged(Screen screen, double mx, double my, int btn, double dx, double dy) {
        return screen.mouseDragged(mx, my, btn, dx, dy);
    }

    public static boolean screenKeyPressed(Screen screen, int key, int scan, int mods) {
        return screen.keyPressed(key, scan, mods);
    }

    public static boolean widgetMouseClicked(AbstractWidget widget, double mx, double my, int btn) {
        return widget.mouseClicked(mx, my, btn);
    }

    public static void hideDebugOverlay(Minecraft mc) {
        if (mc.level != null && !mc.getDebugOverlay().showDebugScreen()) {
            mc.getDebugOverlay().toggleOverlay();
        }
    }

    public static UUID gameProfileId(com.mojang.authlib.GameProfile profile) {
        return profile.getId();
    }

    public static String gameProfileName(com.mojang.authlib.GameProfile profile) {
        return profile.getName();
    }
}
