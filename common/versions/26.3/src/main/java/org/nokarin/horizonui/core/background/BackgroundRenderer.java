/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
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
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;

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
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicInteger;

public class BackgroundRenderer {
    public record FrameSlot(NativeImage image, int delayMs) {}

    private static final Identifier STATIC_KEY =
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "bg_static");

    private static DynamicTexture staticTexture;
    private static Identifier staticSource;
    private static int staticTexW = -1;
    private static int staticTexH = -1;

    private static Identifier[] gpuFrameKeys;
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
    private static Identifier[] pngFrames;
    private static int[] frameDelays;
    private static final AtomicInteger sessionGen = new AtomicInteger(0);
    private static volatile Thread loaderThread;
    private static final Map<String, Identifier> THUMBNAIL_CACHE = new HashMap<>();
    private static final Map<String, String>           CREATOR_CACHE   = new HashMap<>();
    private static final Map<String, Boolean>          GIF_TYPE_CACHE  = new HashMap<>();
    private static String[] cachedBackgroundList;
    private static int cachedBackgroundListGen = -1;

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
            pngFrames = new Identifier[]{
                    Identifier.fromNamespaceAndPath(Constants.MOD_ID, "background/default/default.png")
            };
            return;
        }

        ResourceManager rm = Minecraft.getInstance().getResourceManager();

        Optional<Identifier> gifLoc = rm.listResources(
                "background/" + activeName,
                loc -> loc.getPath().toLowerCase().endsWith(".gif")
        ).keySet().stream().findFirst();

        if (gifLoc.isPresent()) {
            isStatic = false;
            decoding = true;
            spawnLoader(s -> loadGif(gifLoc.get(), rm, s), session);
            return;
        }

        Identifier[] frames = scanFrames(activeName, rm);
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

    public static void renderBackground(GuiGraphicsExtractor g, int width, int height, float delta) {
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

    public static void renderFrozenFrame(GuiGraphicsExtractor g, int width, int height) {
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

    public static Identifier getThumbnailLoc(String name) {
        if (name == null || name.isEmpty()) return null;

        if (name.equals("default"))
            return Identifier.fromNamespaceAndPath(Constants.MOD_ID, "background/default/default.png");

        if (THUMBNAIL_CACHE.containsKey(name)) return THUMBNAIL_CACHE.get(name);

        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        String folder = "background/" + name.toLowerCase();

        Optional<Identifier> gifLoc = rm.listResources(folder,
                loc -> loc.getPath().toLowerCase().endsWith(".gif")).keySet().stream().findFirst();

        Identifier result;
        if (gifLoc.isPresent()) {
            result = gifLoc.get();
        } else {
            Identifier[] frames = scanFrames(name, rm);
            result = frames.length > 0 ? frames[0] : null;
        }

        THUMBNAIL_CACHE.put(name, result);
        return result;
    }

    public static String getExtensionCreator(String bgName) {
        if (bgName == null || bgName.equalsIgnoreCase("default")) return "nokarin";
        if (CREATOR_CACHE.containsKey(bgName)) return CREATOR_CACHE.get(bgName);

        Identifier thumbLoc = getThumbnailLoc(bgName);
        if (thumbLoc == null) return "Unknown";

        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(thumbLoc);
            if (res.isPresent()) {
                String packId = res.get().sourcePackId();
                Pack pack = Minecraft.getInstance().getResourcePackRepository().getPack(packId);
                if (pack != null) {
                    try (Stream<PackResources> opened = pack.open()) {
                        for (PackResources resources : opened.toList()) {
                            try (resources) {
                                IoSupplier<InputStream> supplier = resources.getRootResource("pack.mcmeta");
                                if (supplier == null) {
                                    continue;
                                }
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

    private static void loadGif(Identifier loc, ResourceManager rm, int session) throws Exception {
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

    private static void loadPngSequence(Identifier[] frames, ResourceManager rm, int session) throws Exception {
        List<FrameSlot> loaded = new ArrayList<>();

        for (Identifier loc : frames) {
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
        gpuFrameKeys = new Identifier[count];
        gpuFrameWidths = new int[count];
        gpuFrameHeights = new int[count];
        frameDelays = delays;

        for (int i = 0; i < count; i++) {
            NativeImage img = images[i];
            if (img == null) continue;
            Identifier key = Identifier.fromNamespaceAndPath(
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

    private static void renderAnimatedFrame(GuiGraphicsExtractor g, int width, int height, boolean frozen) {
        if (gpuFrameKeys == null || gpuFrameKeys.length == 0) return;

        int index;
        if (frozen) {
            index = Math.min(frozenIndex, gpuFrameKeys.length - 1);
        } else {
            index = advancePlaybackIndex();
        }

        Identifier key = gpuFrameKeys[index];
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

    private static void renderStatic(GuiGraphicsExtractor g, int width, int height) {
        if (pngFrames == null || pngFrames.length == 0) return;
        ensureStaticTexture(pngFrames[0]);
        if (staticTexture == null || staticTexW <= 0 || staticTexH <= 0) return;
        GfxBlit.cover(g, STATIC_KEY, 0, 0, width, height, staticTexW, staticTexH);
    }

    private static void renderLoadingSplash(GuiGraphicsExtractor g, int width, int height) {
        g.fill(0, 0, width, height, 0xFF141416);
        String text = "Loading Background...";
        int tw = Minecraft.getInstance().font.width(text);
        g.text(Minecraft.getInstance().font, text, (width - tw) / 2, height / 2, 0xFFAAAAAA);
    }

    private static void ensureStaticTexture(Identifier source) {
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
        for (Identifier key : gpuFrameKeys) {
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

    private static Identifier[] scanFrames(String bgName, ResourceManager rm) {
        List<Identifier> list = new ArrayList<>();
        String folder = "background/" + bgName.toLowerCase();

        rm.listResources(folder, loc -> {
            String p = loc.getPath().toLowerCase();
            return (p.endsWith(".png") || p.endsWith(".jpg") || p.endsWith(".jpeg"))
                    && loc.getPath().startsWith(folder);
        }).forEach((loc, res) -> list.add(loc));

        list.sort(Comparator.comparingInt(loc -> extractDigits(loc.getPath())));

        if (list.size() == 1) return new Identifier[]{list.getFirst()};

        return list.stream()
                .filter(loc -> {
                    String fn = loc.getPath().substring(loc.getPath().lastIndexOf('/') + 1);
                    return fn.matches(".*\\d+.*");
                })
                .toArray(Identifier[]::new);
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
