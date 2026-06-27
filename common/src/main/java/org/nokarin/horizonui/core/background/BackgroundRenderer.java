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
import org.nokarin.horizonui.core.background.cache.BackgroundCache;
import org.nokarin.horizonui.core.background.gif.GifDecoder;
import org.nokarin.horizonui.core.config.Config;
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
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class BackgroundRenderer {
    public record FrameSlot(NativeImage image, int delayMs) {}
    private static final ResourceLocation STREAM_KEY =
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "bg_stream");
    private static final int RING_CAPACITY = 4;
    private static final BlockingQueue<FrameSlot> ringBuffer = new ArrayBlockingQueue<>(RING_CAPACITY);
    private static DynamicTexture streamTexture;
    private static int texWidth  = -1;
    private static int texHeight = -1;
    private static long frameClock = 0;
    private static int  currentDelayMs = 0;
    private static String activeName = "default";
    private static volatile boolean isStatic  = false;
    private static volatile boolean decoding  = false;
    private static volatile ResourceLocation[] pngFrames;
    private static final AtomicInteger sessionGen   = new AtomicInteger(0);
    private static volatile Thread      producerThread;
    private static final Map<String, ResourceLocation> THUMBNAIL_CACHE = new HashMap<>();
    private static final Map<String, String>           CREATOR_CACHE   = new HashMap<>();
    private static final Map<String, Boolean>          GIF_TYPE_CACHE  = new HashMap<>();

    // Public API
    static void selectBackground(String name) {
        final int session = sessionGen.incrementAndGet();

        killProducer();
        drainRingBuffer();
        releaseTexture();

        activeName = (name == null || name.isEmpty()) ? "default" : name.toLowerCase();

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
            spawnGifProducer(gifLoc.get(), rm, session);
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
        spawnPngProducer(frames, rm, session);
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
        renderStreamFrame(g, width, height);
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
            RenderSystem.recordRenderCall(BackgroundRenderer::releaseAll);
            return;
        }
        killProducer();
        drainRingBuffer();
        releaseTexture();
        pngFrames       = null;
        isStatic        = false;
        decoding        = false;
        frameClock      = 0;
        currentDelayMs  = 0;
        THUMBNAIL_CACHE.clear();
        CREATOR_CACHE.clear();
        GIF_TYPE_CACHE.clear();
    }

    // Producers
    private static void spawnGifProducer(ResourceLocation loc, ResourceManager rm, int session) {
        Thread t = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted() && sessionGen.get() == session) {
                    try (InputStream s = rm.getResource(loc).get().open()) {
                        GifDecoder.decodeStreaming(s, slot -> {
                            if (sessionGen.get() != session) {
                                slot.image().close();
                                Thread.currentThread().interrupt();
                                return;
                            }
                            try {
                                ringBuffer.put(slot);
                                if (decoding) decoding = false;
                            } catch (InterruptedException e) {
                                slot.image().close();
                                Thread.currentThread().interrupt();
                            }
                        });
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                Constants.LOG.error("GIF producer failed: " + loc);
                Constants.LOG.printStackTrace(e, "BackgroundRenderer: ", "GIF producer");
            } finally {
                drainRingBuffer();
            }
        }, "HorizonUI-GifProducer");

        t.setDaemon(true);
        producerThread = t;
        t.start();
    }

    private static void spawnPngProducer(ResourceLocation[] frames, ResourceManager rm, int session) {
        Thread t = new Thread(() -> {
            int index = 0;
            try {
                while (!Thread.currentThread().isInterrupted() && sessionGen.get() == session) {
                    ResourceLocation loc = frames[index];
                    NativeImage img = null;
                    try {
                        Optional<Resource> res = rm.getResource(loc);
                        if (res.isPresent()) {
                            try (InputStream s = res.get().open()) {
                                img = ImageUtils.loadNativeImage(s, loc.getPath());
                            }
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    } catch (Exception e) {
                        Constants.LOG.error("Failed to stream PNG frame: " + loc);
                        index = (index + 1) % frames.length;
                        continue;
                    }

                    if (img == null) {
                        index = (index + 1) % frames.length;
                        continue;
                    }

                    if (sessionGen.get() != session) {
                        img.close();
                        break;
                    }

                    try {
                        ringBuffer.put(new FrameSlot(img, 0));
                        if (decoding) decoding = false;
                    } catch (InterruptedException e) {
                        img.close();
                        Thread.currentThread().interrupt();
                        break;
                    }

                    index = (index + 1) % frames.length;
                }
            } finally {
                drainRingBuffer();
            }
        }, "HorizonUI-PngProducer");

        t.setDaemon(true);
        producerThread = t;
        t.start();
    }

    // Render helpers
    private static void renderStreamFrame(GuiGraphics g, int width, int height) {
        long now = System.currentTimeMillis();
        if (frameClock == 0) frameClock = now;

        long elapsed = now - frameClock;
        long effectiveDuration = currentDelayMs > 0
                ? currentDelayMs
                : (1000L / Math.max(1, Config.getInstance().getBackgroundFrame()));

        FrameSlot toUpload = null;

        while (elapsed >= effectiveDuration) {
            FrameSlot next = ringBuffer.poll();
            if (next == null) {
                frameClock = now;
                break;
            }
            if (toUpload != null) toUpload.image().close();
            toUpload = next;
            elapsed -= effectiveDuration;
            frameClock += effectiveDuration;

            effectiveDuration = toUpload.delayMs() > 0
                    ? toUpload.delayMs()
                    : (1000L / Math.max(1, Config.getInstance().getBackgroundFrame()));
        }

        if (toUpload != null) {
            currentDelayMs = toUpload.delayMs();
            try {
                ensureTexture(toUpload.image().getWidth(), toUpload.image().getHeight());
                if (streamTexture != null && streamTexture.getPixels() != null) {
                    streamTexture.getPixels().copyFrom(toUpload.image());
                    streamTexture.upload();
                }
            } finally {
                toUpload.image().close();
            }
        }

        if (streamTexture != null) blitTexture(g, width, height);
    }

    private static void renderStatic(GuiGraphics g, int width, int height) {
        if (pngFrames == null || pngFrames.length == 0) return;
        ResourceLocation key = BackgroundCache.getRegisterTexture(pngFrames[0]);
        if (key == null) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        g.blit(key, 0, 0, 0, 0, width, height, width, height);
        RenderSystem.disableBlend();
    }

    private static void renderLoadingSplash(GuiGraphics g, int width, int height) {
        g.fill(0, 0, width, height, 0xFF141416);
        String text = "Loading Background...";
        int tw = Minecraft.getInstance().font.width(text);
        g.drawString(Minecraft.getInstance().font, text, (width - tw) / 2, height / 2, 0xFFAAAAAA);
    }

    private static void blitTexture(GuiGraphics g, int width, int height) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        g.blit(STREAM_KEY, 0, 0, 0f, 0f, width, height, width, height);
        RenderSystem.disableBlend();
    }

    // Texture management
    private static void ensureTexture(int w, int h) {
        if (streamTexture != null && texWidth == w && texHeight == h) return;
        releaseTexture();
        streamTexture = new DynamicTexture(new NativeImage(w, h, false));
        Minecraft.getInstance().getTextureManager().register(STREAM_KEY, streamTexture);
        texWidth  = w;
        texHeight = h;
    }

    private static void releaseTexture() {
        if (streamTexture == null) return;
        Minecraft.getInstance().getTextureManager().release(STREAM_KEY);
        streamTexture.close();
        streamTexture = null;
        texWidth  = -1;
        texHeight = -1;
    }

    // Thread / memory teardown
    private static void killProducer() {
        Thread t = producerThread;
        producerThread = null;
        if (t == null || !t.isAlive()) return;
        t.interrupt();
        try {
            t.join(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void drainRingBuffer() {
        FrameSlot slot;
        while ((slot = ringBuffer.poll()) != null) slot.image().close();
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