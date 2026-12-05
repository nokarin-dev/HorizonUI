/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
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
