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

    // Native image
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

    // Gui blit
    public static void blitTexture(GuiGraphics g, ResourceLocation tex,
                                   int x, int y, int dw, int dh, int tw, int th) {
        g.blit(tex, x, y, dw, dh, 0.0F, 0.0F, tw, th, tw, th);
    }

    // Render state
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

    // Textures
    public static DynamicTexture createDynamicTexture(NativeImage img) {
        return new DynamicTexture(img);
    }

    public static DynamicTexture createDynamicTexture(Supplier<String> name, NativeImage img) {
        return new DynamicTexture(img);
    }

    // Pose stack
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

    // Chat / version
    public static void sendPlayerMessage(LocalPlayer player, Component text) {
        player.sendSystemMessage(text);
    }

    public static void sendSourceMessage(CommandSourceStack source, Component text) {
        source.sendSystemMessage(text);
    }

    public static String mcVersionName() {
        return SharedConstants.getCurrentVersion().getName();
    }

    // Tooltips / input / misc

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
