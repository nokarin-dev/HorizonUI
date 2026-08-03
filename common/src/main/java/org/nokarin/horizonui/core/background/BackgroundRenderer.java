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

import org.nokarin.horizonui.utils.McCompat;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.gif.GifDecoder;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.utils.GfxBlit;
import org.nokarin.horizonui.utils.ImageUtils;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.client.gui.GuiGraphics;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class BackgroundRenderer {
    public record FrameSlot(NativeImage image, int delayMs) {}

    private static final ResourceLocation STATIC_KEY =
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "bg_static");

    private static DynamicTexture staticTexture;
    private static ResourceLocation staticSource;
    private static int staticTexW = -1;
    private static int staticTexH = -1;

    private static ResourceLocation[] gpuFrameKeys;
    private static int[] gpuFrameWidths;
    private static int[] gpuFrameHeights;

    private static long frameClock = 0;
    private static int playbackIndex = 0;
    private static int frozenIndex = 0;
    private static int cachedBackgroundFps = -1;
    private static String activeName = "default";
    private static volatile boolean isStatic  = false;
    private static volatile boolean decoding  = false;
    private static volatile boolean animationPaused = false;
    private static ResourceLocation[] pngFrames;
    private static int[] frameDelays;
    private static final AtomicInteger sessionGen = new AtomicInteger(0);
    private static volatile Thread loaderThread;
    private static final Map<String, ResourceLocation> THUMBNAIL_CACHE = new HashMap<>();
    private static final Map<String, String>           CREATOR_CACHE   = new HashMap<>();
    private static final Map<String, Boolean>          GIF_TYPE_CACHE  = new HashMap<>();
    private static String[] cachedBackgroundList;
    private static int cachedBackgroundListGen = -1;

    // Public API
    static void selectBackground(String name) {
        final int session = sessionGen.incrementAndGet();

        cancelLoader();
        releaseGpuFrames();
        releaseStaticTexture();
        cachedBackgroundFps = -1;

        activeName = (name == null || name.isEmpty()) ? "default" : name.toLowerCase();
        playbackIndex = 0;
        frozenIndex = 0;
        frameClock = 0;

        if (activeName.equals("default")) {
            isStatic  = true;
            decoding  = false;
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
            isStatic = false;
            decoding = true;
            spawnLoader(s -> loadGif(gifLoc.get(), rm, s), session);
            return;
        }

        ResourceLocation[] frames = scanFrames(activeName, rm);
        pngFrames = frames;

        if (frames.length == 0) return;

        if (frames.length == 1) {
            isStatic = true;
            decoding = false;
            return;
        }

        isStatic = false;
        decoding = true;
        spawnLoader(s -> loadPngSequence(frames, rm, s), session);
    }

    public static void renderBackground(GuiGraphics g, int width, int height, float delta) {
        if (isStatic) {
            renderStatic(g, width, height);
            return;
        }
        if (decoding) {
            renderLoadingSplash(g, width, height);
            return;
        }
        renderAnimatedFrame(g, width, height, false);
    }

    public static void renderFrozenFrame(GuiGraphics g, int width, int height) {
        if (isStatic) {
            renderStatic(g, width, height);
            return;
        }
        if (decoding || gpuFrameKeys == null || gpuFrameKeys.length == 0) {
            renderLoadingSplash(g, width, height);
            return;
        }
        renderAnimatedFrame(g, width, height, true);
    }

    public static void setAnimationPaused(boolean paused) {
        animationPaused = paused;
    }

    public static void invalidateBackgroundList() {
        cachedBackgroundList = null;
        cachedBackgroundListGen = -1;
        THUMBNAIL_CACHE.clear();
        GIF_TYPE_CACHE.clear();
    }

    public static String[] getAvailableBackgrounds() {
        int gen = sessionGen.get();
        if (cachedBackgroundList != null && cachedBackgroundListGen == gen) {
            return cachedBackgroundList;
        }

        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        Set<String> found = new HashSet<>();
        rm.listResources("background", loc -> {
            String p = loc.getPath().toLowerCase();
            return p.endsWith(".png") || p.endsWith(".jpg") || p.endsWith(".jpeg") || p.endsWith(".gif");
        }).forEach((loc, res) -> {
            String[] parts = loc.getPath().split("/");
            if (parts.length >= 2) found.add(parts[1].toLowerCase());
        });

        cachedBackgroundList = found.toArray(new String[0]);
        cachedBackgroundListGen = gen;
        return cachedBackgroundList;
    }

    public static boolean isGifBackground(String name) {
        if (name == null) return false;
        Boolean cached = GIF_TYPE_CACHE.get(name);
        if (cached != null) return cached;
        boolean result = !Minecraft.getInstance().getResourceManager()
                .listResources("background/" + name.toLowerCase(),
                        loc -> loc.getPath().toLowerCase().endsWith(".gif"))
                .isEmpty();
        GIF_TYPE_CACHE.put(name, result);
        return result;
    }

    public static ResourceLocation getThumbnailLoc(String name) {
        if (name == null || name.isEmpty()) return null;

        if (name.equals("default"))
            return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "background/default/default.png");

        if (THUMBNAIL_CACHE.containsKey(name)) return THUMBNAIL_CACHE.get(name);

        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        String folder = "background/" + name.toLowerCase();

        Optional<ResourceLocation> gifLoc = rm.listResources(folder,
                loc -> loc.getPath().toLowerCase().endsWith(".gif")).keySet().stream().findFirst();

        ResourceLocation result;
        if (gifLoc.isPresent()) {
            result = gifLoc.get();
        } else {
            ResourceLocation[] frames = scanFrames(name, rm);
            result = frames.length > 0 ? frames[0] : null;
        }

        THUMBNAIL_CACHE.put(name, result);
        return result;
    }

    public static String getExtensionCreator(String bgName) {
        if (bgName == null || bgName.equalsIgnoreCase("default")) return "nokarin";
        if (CREATOR_CACHE.containsKey(bgName)) return CREATOR_CACHE.get(bgName);

        ResourceLocation thumbLoc = getThumbnailLoc(bgName);
        if (thumbLoc == null) return "Unknown";

        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(thumbLoc);
            if (res.isPresent()) {
                String packId = res.get().sourcePackId();
                Pack pack = Minecraft.getInstance().getResourcePackRepository().getPack(packId);
                if (pack != null) {
                    try (PackResources resources = pack.open()) {
                        IoSupplier<InputStream> supplier = resources.getRootResource("pack.mcmeta");
                        if (supplier != null) {
                            try (InputStream is = supplier.get()) {
                                JsonObject json = JsonParser.parseReader(
                                        new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();
                                if (json.has("pack")) {
                                    JsonObject packObj = json.getAsJsonObject("pack");
                                    if (packObj.has("creator")) {
                                        String creator = packObj.get("creator").getAsString();
                                        CREATOR_CACHE.put(bgName, creator);
                                        return creator;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Constants.LOG.error("Failed to read creator from pack.mcmeta for background: " + bgName);
        }

        CREATOR_CACHE.put(bgName, "Unknown");
        return "Unknown";
    }

    public static String  getActiveName()      { return activeName; }
    public static boolean isUsingExtension()   { return !activeName.equals("default"); }

    public static void releaseAll() {
        if (!RenderSystem.isOnRenderThread()) {
            McCompat.runOnRenderThread(BackgroundRenderer::releaseAll);
            return;
        }
        cancelLoader();
        releaseGpuFrames();
        releaseStaticTexture();
        pngFrames       = null;
        isStatic        = false;
        decoding        = false;
        animationPaused = false;
        frameClock      = 0;
        playbackIndex   = 0;
        frozenIndex     = 0;
        cachedBackgroundFps = -1;
        cachedBackgroundList = null;
        cachedBackgroundListGen = -1;
        THUMBNAIL_CACHE.clear();
        CREATOR_CACHE.clear();
        GIF_TYPE_CACHE.clear();
    }

    // Loaders
    @FunctionalInterface
    private interface LoaderTask {
        void run(int session) throws Exception;
    }

    private static void spawnLoader(LoaderTask task, int session) {
        Thread t = new Thread(() -> {
            try {
                task.run(session);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                Constants.LOG.error("Background loader failed for: " + activeName);
                Constants.LOG.printStackTrace(e, "BackgroundRenderer: ", "loader");
            }
        }, "HorizonUI-BgLoader");

        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        loaderThread = t;
        t.start();
    }

    private static void loadGif(ResourceLocation loc, ResourceManager rm, int session) throws Exception {
        List<FrameSlot> frames;
        try (InputStream s = rm.getResource(loc).get().open()) {
            frames = GifDecoder.decodeAll(s);
        }

        if (sessionGen.get() != session) {
            closeFrames(frames);
            return;
        }

        if (frames.isEmpty()) return;
        applyLoadedFrames(frames, session);
    }

    private static void loadPngSequence(ResourceLocation[] frames, ResourceManager rm, int session) throws Exception {
        List<FrameSlot> loaded = new ArrayList<>();

        for (ResourceLocation loc : frames) {
            if (Thread.currentThread().isInterrupted() || sessionGen.get() != session) {
                closeFrames(loaded);
                return;
            }

            Optional<Resource> res = rm.getResource(loc);
            if (res.isEmpty()) continue;

            try (InputStream s = res.get().open()) {
                NativeImage img = ImageUtils.loadNativeImage(s, loc.getPath());
                if (img != null) {
                    img = ImageUtils.limitBackgroundSize(img);
                    loaded.add(new FrameSlot(img, 0));
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to decode frame: " + loc);
            }
        }

        if (sessionGen.get() != session) {
            closeFrames(loaded);
            return;
        }

        if (loaded.isEmpty()) return;
        applyLoadedFrames(loaded, session);
    }

    private static void applyLoadedFrames(List<FrameSlot> frames, int session) {
        if (sessionGen.get() != session) {
            closeFrames(frames);
            return;
        }

        int[] delays = new int[frames.size()];
        NativeImage[] images = new NativeImage[frames.size()];
        for (int i = 0; i < frames.size(); i++) {
            FrameSlot slot = frames.get(i);
            images[i] = ImageUtils.limitBackgroundSize(slot.image());
            delays[i] = slot.delayMs();
        }

        if (RenderSystem.isOnRenderThread()) {
            uploadGpuFrames(session, images, delays);
        } else {
            McCompat.runOnRenderThread(() -> uploadGpuFrames(session, images, delays));
        }
    }

    private static void uploadGpuFrames(int session, NativeImage[] images, int[] delays) {
        if (sessionGen.get() != session) {
            for (NativeImage img : images) {
                if (img != null) img.close();
            }
            return;
        }

        releaseGpuFrames();
        int count = images.length;
        gpuFrameKeys = new ResourceLocation[count];
        gpuFrameWidths = new int[count];
        gpuFrameHeights = new int[count];
        frameDelays = delays;

        for (int i = 0; i < count; i++) {
            NativeImage img = images[i];
            if (img == null) continue;
            ResourceLocation key = ResourceLocation.fromNamespaceAndPath(
                    Constants.MOD_ID, "bg_frame/" + i);
            DynamicTexture tex = McCompat.createDynamicTexture(img);
            tex.upload();
            Minecraft.getInstance().getTextureManager().register(key, tex);
            gpuFrameKeys[i] = key;
            gpuFrameWidths[i] = img.getWidth();
            gpuFrameHeights[i] = img.getHeight();
        }

        playbackIndex = 0;
        frozenIndex = 0;
        frameClock = 0;
        decoding = false;
    }

    private static void closeFrames(List<FrameSlot> frames) {
        for (FrameSlot slot : frames) {
            if (slot.image() != null) slot.image().close();
        }
    }

    // Render helpers
    private static void renderAnimatedFrame(GuiGraphics g, int width, int height, boolean frozen) {
        if (gpuFrameKeys == null || gpuFrameKeys.length == 0) return;

        int index;
        if (frozen) {
            index = Math.min(frozenIndex, gpuFrameKeys.length - 1);
        } else {
            index = advancePlaybackIndex();
        }

        ResourceLocation key = gpuFrameKeys[index];
        if (key == null) return;
        int fw = gpuFrameWidths[index];
        int fh = gpuFrameHeights[index];
        if (fw <= 0 || fh <= 0) return;
        GfxBlit.cover(g, key, 0, 0, width, height, fw, fh);
    }

    private static int advancePlaybackIndex() {
        if (gpuFrameKeys == null || gpuFrameKeys.length == 0) return 0;

        long now = System.currentTimeMillis();
        if (frameClock == 0) frameClock = now;

        if (!animationPaused && gpuFrameKeys.length > 1) {
            long delay = frameDelays[playbackIndex] > 0
                    ? frameDelays[playbackIndex]
                    : (1000L / Math.max(1, backgroundFps()));

            if (now - frameClock >= delay) {
                playbackIndex = (playbackIndex + 1) % gpuFrameKeys.length;
                frameClock = now;
            }
        }

        frozenIndex = playbackIndex;
        return playbackIndex;
    }

    private static int backgroundFps() {
        if (cachedBackgroundFps <= 0) {
            cachedBackgroundFps = Math.max(1, Config.getInstance().getBackgroundFrame());
        }
        return cachedBackgroundFps;
    }

    private static void renderStatic(GuiGraphics g, int width, int height) {
        if (pngFrames == null || pngFrames.length == 0) return;
        ensureStaticTexture(pngFrames[0]);
        if (staticTexture == null || staticTexW <= 0 || staticTexH <= 0) return;
        GfxBlit.cover(g, STATIC_KEY, 0, 0, width, height, staticTexW, staticTexH);
    }

    private static void renderLoadingSplash(GuiGraphics g, int width, int height) {
        g.fill(0, 0, width, height, 0xFF141416);
        String text = "Loading Background...";
        int tw = Minecraft.getInstance().font.width(text);
        g.drawString(Minecraft.getInstance().font, text, (width - tw) / 2, height / 2, 0xFFAAAAAA);
    }

    // Texture management
    private static void ensureStaticTexture(ResourceLocation source) {
        if (source == null) return;
        if (staticTexture != null && source.equals(staticSource)) return;
        releaseStaticTexture();
        if (!RenderSystem.isOnRenderThread()) {
            McCompat.runOnRenderThread(() -> ensureStaticTexture(source));
            return;
        }
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(source);
            if (res.isEmpty()) return;
            NativeImage img;
            try (InputStream s = res.get().open()) {
                if (ImageUtils.isGif(source.getPath())) {
                    img = GifDecoder.decodeFirstFrame(s);
                } else {
                    img = ImageUtils.loadNativeImage(s, source.getPath());
                }
            }
            if (img == null) return;
            img = ImageUtils.limitBackgroundSize(img);
            staticTexW = img.getWidth();
            staticTexH = img.getHeight();
            staticTexture = McCompat.createDynamicTexture(img);
            staticTexture.upload();
            Minecraft.getInstance().getTextureManager().register(STATIC_KEY, staticTexture);
            staticSource = source;
        } catch (Exception e) {
            Constants.LOG.error("Failed to load static background: " + e.getMessage());
        }
    }

    private static void releaseStaticTexture() {
        if (staticTexture == null) return;
        if (RenderSystem.isOnRenderThread()) {
            Minecraft.getInstance().getTextureManager().release(STATIC_KEY);
            staticTexture.close();
        } else {
            McCompat.runOnRenderThread(BackgroundRenderer::releaseStaticTexture);
            return;
        }
        staticTexture = null;
        staticSource = null;
        staticTexW = -1;
        staticTexH = -1;
    }

    private static void releaseGpuFrames() {
        if (gpuFrameKeys == null) return;
        if (!RenderSystem.isOnRenderThread()) {
            McCompat.runOnRenderThread(BackgroundRenderer::releaseGpuFrames);
            return;
        }
        for (ResourceLocation key : gpuFrameKeys) {
            if (key == null) continue;
            DynamicTexture tex = (DynamicTexture) Minecraft.getInstance()
                    .getTextureManager().getTexture(key);
            Minecraft.getInstance().getTextureManager().release(key);
            if (tex != null) tex.close();
        }
        gpuFrameKeys = null;
        gpuFrameWidths = null;
        gpuFrameHeights = null;
        frameDelays = null;
    }

    // Thread teardown
    private static void cancelLoader() {
        Thread t = loaderThread;
        loaderThread = null;
        if (t == null || !t.isAlive()) return;
        t.interrupt();
        try {
            t.join(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Frame scanning
    private static ResourceLocation[] scanFrames(String bgName, ResourceManager rm) {
        List<ResourceLocation> list = new ArrayList<>();
        String folder = "background/" + bgName.toLowerCase();

        rm.listResources(folder, loc -> {
            String p = loc.getPath().toLowerCase();
            return (p.endsWith(".png") || p.endsWith(".jpg") || p.endsWith(".jpeg"))
                    && loc.getPath().startsWith(folder);
        }).forEach((loc, res) -> list.add(loc));

        list.sort(Comparator.comparingInt(loc -> extractDigits(loc.getPath())));

        if (list.size() == 1) return new ResourceLocation[]{list.getFirst()};

        return list.stream()
                .filter(loc -> {
                    String fn = loc.getPath().substring(loc.getPath().lastIndexOf('/') + 1);
                    return fn.matches(".*\\d+.*");
                })
                .toArray(ResourceLocation[]::new);
    }

    private static int extractDigits(String path) {
        int lastSlash = path.lastIndexOf('/');
        int num = 0;
        boolean hasDigit = false;
        for (int i = lastSlash + 1; i < path.length(); i++) {
            char c = path.charAt(i);
            if (c >= '0' && c <= '9') {
                num = num * 10 + (c - '0');
                hasDigit = true;
            }
        }
        return hasDigit ? num : Integer.MAX_VALUE;
    }
}
