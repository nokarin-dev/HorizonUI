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
package org.nokarin.horizonui.core.background;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.gif.GifDecoder;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.utils.ImageUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.client.gui.GuiGraphics;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class BackgroundRenderer {
    private static final ResourceLocation STREAM_KEY = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "bg_stream");
    private static DynamicTexture streamTexture;
    private static int currentFrame = 0;
    private static float frameAccMs = 0f;
    private static String activeName = "default";
    private static boolean isGif = false;
    private static boolean isStatic = false;
    private static ResourceLocation[] pngFrames;
    private static GifDecoder.GifData gifData;
    private static int gifWidth, gifHeight;
    private static int texWidth = -1, texHeight = -1;
    private static volatile boolean decoding = false;
    private static int lastUploadedFrame = -1;
    private static int lastUploadedGifFrame = -1;
    private static CompletableFuture<Void> currentDecodeTask;

    static void selectBackground(String name) {
        if (decoding) return;

        releaseState();

        activeName = (name == null || name.isEmpty()) ? "default" : name.toLowerCase();
        currentFrame = 0;
        frameAccMs = 0f;

        if (activeName.equals("default")) {
            isStatic = true;
            isGif = false;
            gifData = null;
            pngFrames = new ResourceLocation[]{
                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "background/default/default.png")
            };
            return;
        }

        ResourceManager rm = Minecraft.getInstance().getResourceManager();

        Optional<ResourceLocation> gifLoc = rm.listResources(
                "background/" + activeName,
                loc -> loc.getPath().toLowerCase().endsWith(".gif")
        ).keySet().stream().findFirst();

        if (gifLoc.isPresent()) {
            ResourceLocation loc = gifLoc.get();

            if (currentDecodeTask != null && !currentDecodeTask.isDone()) {
                currentDecodeTask.cancel(true);
            }

            decoding = true;
            currentDecodeTask = CompletableFuture.runAsync(() -> {
                try (InputStream s = rm.getResource(loc).get().open()) {
                    GifDecoder.GifData data = GifDecoder.decode(s);
                    if (data != null && data.frameCount() > 0) {
                        gifData = data;
                        gifWidth = data.width();
                        gifHeight = data.height();
                        isGif = true;
                        isStatic = false;
                    } else {
                        Constants.LOG.warn("GIF decode returned no frames: %s", loc);
                    }
                } catch (Exception e) {
                    Constants.LOG.error("Failed to load GIF: " + loc);
                    Constants.LOG.printStackTrace(e, "BackgroundRenderer: ", "Verbose Info");
                } finally {
                    decoding = false;
                }
            });
            return;
        }

        ResourceLocation[] frames = scanFrames(activeName);
        if (frames.length > 0) {
            pngFrames = frames;
            isStatic = (frames.length == 1);
            isGif = false;
        }
    }

    public static void renderBackground(GuiGraphics g, int width, int height, float delta) {
        if (decoding) {
            g.fill(0, 0, width, height, 0xFF141416);

            String loadText = "Loading Background...";
            int textWidth = Minecraft.getInstance().font.width(loadText);
            g.drawString(Minecraft.getInstance().font, loadText, (width - textWidth) / 2, height / 2, 0xFFAAAAAA);
            return;
        }

        if (isGif) {
            renderGifFrame(g, width, height, delta);
        } else if (pngFrames != null && pngFrames.length > 0) {
            renderPngFrame(g, width, height, delta);
        }
    }

    private static void renderGifFrame(GuiGraphics g, int width, int height, float delta) {
        if (gifData == null) return;
        int frameCount = gifData.frameCount();
        if (frameCount == 0) return;

        ensureTexture(gifWidth, gifHeight);
        if (streamTexture == null) return;

        if (currentFrame != lastUploadedGifFrame) {
            int[] px = gifData.frames()[currentFrame];
            if (px != null) {
                uploadArgbToTexture(px, gifWidth, gifHeight);
                lastUploadedGifFrame = currentFrame;
            }
        }

        blitTexture(g, width, height);
        advanceFrame(frameCount, gifData.delaysMs()[currentFrame], delta);
    }

    private static void renderPngFrame(GuiGraphics g, int width, int height, float delta) {
        if (pngFrames == null || pngFrames.length == 0) return;

        if (currentFrame != lastUploadedFrame) {
            ResourceLocation loc = pngFrames[currentFrame];
            ResourceManager rm = Minecraft.getInstance().getResourceManager();

            try {
                Optional<Resource> res = rm.getResource(loc);
                if (res.isPresent()) {
                    try (InputStream s = res.get().open()) {
                        try (NativeImage img = ImageUtils.loadNativeImage(s, loc.getPath())) {
                            ensureTexture(img.getWidth(), img.getHeight());
                            if (streamTexture != null) {
                                NativeImage tex = streamTexture.getPixels();
                                if (tex != null) {
                                    tex.copyFrom(img);
                                    streamTexture.upload();
                                    lastUploadedFrame = currentFrame;
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to load PNG frame: " + loc);
                lastUploadedFrame = -1;
                return;
            }
        }

        blitTexture(g, width, height);

        if (!isStatic) {
            long frameDuration = 1000L / Math.max(1, Config.getInstance().getBackgroundFrame());
            advanceFrame(pngFrames.length, (int) frameDuration, delta);
        }
    }

    private static void ensureTexture(int w, int h) {
        if (streamTexture != null && texWidth == w && texHeight == h) return;

        releaseTexture();
        NativeImage img = new NativeImage(w, h, false);
        streamTexture = new DynamicTexture(img);
        Minecraft.getInstance().getTextureManager().register(STREAM_KEY, streamTexture);
        texWidth = w;
        texHeight = h;
    }

    private static void uploadArgbToTexture(int[] argb, int w, int h) {
        NativeImage tex = streamTexture.getPixels();
        if (tex == null) return;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = argb[y * w + x];
                int a = (c >> 24) & 0xFF;
                int r = (c >> 16) & 0xFF;
                int gv = (c >> 8) & 0xFF;
                int b = c & 0xFF;
                tex.setPixelRGBA(x, y, (a << 24) | (b << 16) | (gv << 8) | r);
            }
        }
        streamTexture.upload();
    }

    private static void blitTexture(GuiGraphics g, int width, int height) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        g.blit(STREAM_KEY, 0, 0, 0f, 0f, width, height, width, height);

        RenderSystem.disableBlend();
    }

    private static void advanceFrame(int frameCount, int frameDurationMs, float delta) {
        if (frameCount <= 1) return;
        frameAccMs += delta * 50f;
        if (frameAccMs >= frameDurationMs) {
            frameAccMs -= frameDurationMs;
            currentFrame = (currentFrame + 1) % frameCount;
        }
    }

    public static String[] getAvailableBackgrounds() {
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        Set<String> found = new HashSet<>();

        rm.listResources("background", loc -> {
            String p = loc.getPath().toLowerCase();
            return p.endsWith(".png") || p.endsWith(".jpg") || p.endsWith(".jpeg") || p.endsWith(".gif");
        }).forEach((loc, res) -> {
            String[] parts = loc.getPath().split("/");
            if (parts.length >= 2) found.add(parts[1].toLowerCase());
        });

        return found.toArray(new String[0]);
    }

    public static boolean isGifBackground(String name) {
        if (name == null) return false;
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        return !rm.listResources("background/" + name.toLowerCase(),
                loc -> loc.getPath().toLowerCase().endsWith(".gif")).isEmpty();
    }

    public static ResourceLocation getThumbnailLoc(String name) {
        if (name == null || name.isEmpty()) return null;

        if (name.equals("default")) {
            return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "background/default/default.png");
        }

        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        String folder = "background/" + name.toLowerCase();

        Optional<ResourceLocation> gifLoc = rm.listResources(folder,
                loc -> loc.getPath().toLowerCase().endsWith(".gif")).keySet().stream().findFirst();
        if (gifLoc.isPresent()) return gifLoc.get();

        ResourceLocation[] frames = scanFrames(name);
        return frames.length > 0 ? frames[0] : null;
    }

    public static String getActiveName() { return activeName; }
    public static boolean isUsingExtension() { return !activeName.equals("default"); }

    public static void releaseAll() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(BackgroundRenderer::releaseAll);
            return;
        }
        releaseState();
        releaseTexture();
    }

    private static void releaseState() {
        pngFrames = null;
        gifData = null;
        isGif = false;
        isStatic = false;
        currentFrame = 0;
        frameAccMs = 0f;
        lastUploadedFrame = -1;
        lastUploadedGifFrame = -1;
    }

    private static void releaseTexture() {
        if (streamTexture != null) {
            Minecraft.getInstance().getTextureManager().release(STREAM_KEY);
            streamTexture.close();
            streamTexture = null;
            texWidth = -1;
            texHeight = -1;
        }
    }

    private static ResourceLocation[] scanFrames(String bgName) {
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        List<ResourceLocation> list = new ArrayList<>();
        String folder = "background/" + bgName.toLowerCase();

        rm.listResources(folder, loc -> {
            String p = loc.getPath().toLowerCase();
            return (p.endsWith(".png") || p.endsWith(".jpg") || p.endsWith(".jpeg"))
                    && loc.getPath().startsWith(folder);
        }).forEach((loc, res) -> list.add(loc));

        list.sort(Comparator.comparingInt(loc -> {
            String fn = loc.getPath().substring(loc.getPath().lastIndexOf('/') + 1);
            String digits = fn.replaceAll("\\D+", "");
            try { return Integer.parseInt(digits); } catch (NumberFormatException e) { return Integer.MAX_VALUE; }
        }));

        return list.stream()
                .filter(loc -> {
                    String fn = loc.getPath().substring(loc.getPath().lastIndexOf('/') + 1);
                    return fn.matches(".*\\d+.*");
                })
                .toArray(ResourceLocation[]::new);
    }
}