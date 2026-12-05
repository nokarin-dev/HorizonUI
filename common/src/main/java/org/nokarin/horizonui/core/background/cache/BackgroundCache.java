/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.background.cache;

import org.nokarin.horizonui.utils.McCompat;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.gif.GifDecoder;
import org.nokarin.horizonui.utils.ImageUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class BackgroundCache {
    private static final int MAX_THUMBS = 24;
    private static final int THUMB_MAX_PX = 128;

    private static final Map<ResourceLocation, DynamicTexture> thumbCache =
            new LinkedHashMap<>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<ResourceLocation, DynamicTexture> eldest) {
                    if (size() <= MAX_THUMBS) return false;
                    releaseEntry(eldest.getKey(), eldest.getValue());
                    return true;
                }
            };

    private static final Set<ResourceLocation> pending =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    private static final Map<ResourceLocation, int[]> sizes = new HashMap<>();
    private static final ConcurrentLinkedQueue<PendingThumb> decodeQueue = new ConcurrentLinkedQueue<>();
    private static final AtomicBoolean workerRunning = new AtomicBoolean(false);

    private record PendingThumb(ResourceLocation source, ResourceLocation key) {}

    private static void releaseEntry(ResourceLocation key, DynamicTexture tex) {
        if (key == null || tex == null) return;
        sizes.remove(key);
        if (RenderSystem.isOnRenderThread()) {
            Minecraft.getInstance().getTextureManager().release(key);
            tex.close();
        } else {
            McCompat.runOnRenderThread(() -> {
                Minecraft.getInstance().getTextureManager().release(key);
                tex.close();
            });
        }
    }

    private static ResourceLocation toCacheKey(ResourceLocation location) {
        String id = location.getNamespace() + ":" + location.getPath();
        int hash = id.hashCode();
        String hex = Integer.toHexString(hash);
        if (hex.startsWith("-")) hex = "n" + hex.substring(1);
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "thumb/" + hex);
    }

    public static ResourceLocation requestThumbnail(ResourceLocation location) {
        if (location == null || !ImageUtils.isSupportedFormat(location.getPath())) return null;

        ResourceLocation key = toCacheKey(location);
        if (thumbCache.containsKey(key)) return key;

        if (pending.add(key)) {
            decodeQueue.offer(new PendingThumb(location, key));
            ensureWorker();
        }
        return key;
    }

    private static void ensureWorker() {
        if (!workerRunning.compareAndSet(false, true)) return;
        Thread t = new Thread(BackgroundCache::workerLoop, "HorizonUI-ThumbLoader");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static void workerLoop() {
        try {
            while (true) {
                PendingThumb job = decodeQueue.poll();
                if (job == null) break;

                if (thumbCache.containsKey(job.key())) {
                    pending.remove(job.key());
                    continue;
                }

                try {
                    Optional<Resource> res = Minecraft.getInstance()
                            .getResourceManager().getResource(job.source());
                    if (res.isEmpty()) {
                        pending.remove(job.key());
                        continue;
                    }

                    NativeImage img;
                    try (InputStream s = res.get().open()) {
                        if (ImageUtils.isGif(job.source().getPath())) {
                            img = GifDecoder.decodeFirstFrame(s);
                        } else {
                            img = ImageUtils.loadNativeImage(s, job.source().getPath());
                        }
                    }

                    if (img == null) {
                        pending.remove(job.key());
                        continue;
                    }

                    NativeImage scaled = ImageUtils.downscale(img, THUMB_MAX_PX);
                    int w = scaled.getWidth();
                    int h = scaled.getHeight();
                    McCompat.runOnRenderThread(() -> registerThumb(job.key(), scaled, w, h));
                } catch (Exception e) {
                    pending.remove(job.key());
                    Constants.LOG.error("Thumbnail decode failed for " + job.source() + ": " + e.getMessage());
                }
            }
        } finally {
            workerRunning.set(false);
            if (!decodeQueue.isEmpty()) ensureWorker();
        }
    }

    private static void registerThumb(ResourceLocation key, NativeImage img, int w, int h) {
        pending.remove(key);
        if (thumbCache.containsKey(key)) {
            img.close();
            return;
        }
        try {
            DynamicTexture tex = McCompat.createDynamicTexture(img);
            tex.upload();
            Minecraft.getInstance().getTextureManager().register(key, tex);
            thumbCache.put(key, tex);
            sizes.put(key, new int[]{w, h});
        } catch (Exception e) {
            img.close();
            Constants.LOG.error("Thumbnail upload failed: " + e.getMessage());
        }
    }

    public static boolean isThumbnailLoaded(ResourceLocation key) {
        return key != null && thumbCache.containsKey(key);
    }

    public static int[] getSize(ResourceLocation key) {
        int[] stored = sizes.get(key);
        if (stored != null) return stored;
        DynamicTexture tex = thumbCache.get(key);
        if (tex == null || tex.getPixels() == null) return null;
        return new int[]{tex.getPixels().getWidth(), tex.getPixels().getHeight()};
    }

    public static int textureWidth(ResourceLocation key) {
        int[] s = getSize(key);
        return s != null ? s[0] : 0;
    }

    public static int textureHeight(ResourceLocation key) {
        int[] s = getSize(key);
        return s != null ? s[1] : 0;
    }

    public static void clear() {
        if (!RenderSystem.isOnRenderThread()) {
            McCompat.runOnRenderThread(BackgroundCache::clear);
            return;
        }
        decodeQueue.clear();
        for (Map.Entry<ResourceLocation, DynamicTexture> entry : thumbCache.entrySet()) {
            releaseEntry(entry.getKey(), entry.getValue());
        }
        thumbCache.clear();
        sizes.clear();
        pending.clear();
    }

    /** @deprecated use {@link #requestThumbnail(ResourceLocation)} */
    @Deprecated
    public static ResourceLocation getThumbnailTexture(ResourceLocation location) {
        return requestThumbnail(location);
    }
}
