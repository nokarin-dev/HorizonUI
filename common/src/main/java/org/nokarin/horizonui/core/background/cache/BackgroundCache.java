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
