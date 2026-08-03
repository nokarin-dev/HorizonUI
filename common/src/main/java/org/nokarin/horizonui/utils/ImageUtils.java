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
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public class ImageUtils {
    public static final int MAX_BACKGROUND_PX = 1920;

    public static NativeImage loadNativeImage(byte[] bytes, String path) throws Exception {
        if (path != null && path.toLowerCase().endsWith(".png")) {
            try (InputStream stream = new ByteArrayInputStream(bytes)) {
                return NativeImage.read(stream);
            } catch (IOException e) {
                throw new IOException("Failed to load PNG: " + path, e);
            }
        }

        ByteBuffer buf = MemoryUtil.memAlloc(bytes.length);
        ByteBuffer decoded = null;
        try {
            buf.put(bytes).flip();
            IntBuffer w = MemoryUtil.memAllocInt(1);
            IntBuffer h = MemoryUtil.memAllocInt(1);
            IntBuffer c = MemoryUtil.memAllocInt(1);
            try {
                decoded = STBImage.stbi_load_from_memory(buf, w, h, c, 4);
                if (decoded == null) throw new IOException("STB decode failed: " + STBImage.stbi_failure_reason());

                int iw = w.get(0), ih = h.get(0);
                NativeImage img = new NativeImage(iw, ih, true);
                IntBuffer pixels = decoded.asIntBuffer();
                int[] row = new int[iw];
                for (int y = 0; y < ih; y++) {
                    pixels.position(y * iw);
                    pixels.get(row);
                    for (int x = 0; x < iw; x++) {
                        int abgr = row[x];
                        int argb = (abgr & 0xFF00FF00) | ((abgr & 0xFF) << 16) | ((abgr >> 16) & 0xFF);
                        McCompat.setPixel(img, x, y, argb);
                    }
                }
                return img;
            } finally {
                MemoryUtil.memFree(w);
                MemoryUtil.memFree(h);
                MemoryUtil.memFree(c);
            }
        } finally {
            if (decoded != null) STBImage.stbi_image_free(decoded);
            MemoryUtil.memFree(buf);
        }
    }

    public static NativeImage loadNativeImage(InputStream stream, String path) throws Exception {
        return loadNativeImage(stream.readAllBytes(), path);
    }

    public static NativeImage downscale(NativeImage src, int maxPx) {
        if (src == null || maxPx <= 0) return src;
        int w = src.getWidth(), h = src.getHeight();
        if (w <= maxPx && h <= maxPx) return src;

        float scale = maxPx / (float) Math.max(w, h);
        int nw = Math.max(1, Math.round(w * scale));
        int nh = Math.max(1, Math.round(h * scale));
        NativeImage dst = new NativeImage(nw, nh, false);
        for (int y = 0; y < nh; y++) {
            int sy = Math.min(h - 1, Math.round(y / scale));
            for (int x = 0; x < nw; x++) {
                int sx = Math.min(w - 1, Math.round(x / scale));
                McCompat.setPixel(dst, x, y, McCompat.getPixel(src, sx, sy));
            }
        }
        src.close();
        return dst;
    }

    public static NativeImage limitBackgroundSize(NativeImage img) {
        return downscale(img, MAX_BACKGROUND_PX);
    }

    public static boolean isSupportedFormat(String path) {
        if (path == null || path.isEmpty()) return false;
        String p = path.toLowerCase();
        return p.endsWith(".png") || p.endsWith(".jpg") || p.endsWith(".jpeg") || p.endsWith(".gif");
    }

    public static boolean isGif(String path) {
        return path != null && path.toLowerCase().endsWith(".gif");
    }
}
