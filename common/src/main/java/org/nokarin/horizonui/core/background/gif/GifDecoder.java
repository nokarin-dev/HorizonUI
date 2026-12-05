/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.background.gif;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.BackgroundRenderer;
import org.nokarin.horizonui.utils.ImageUtils;
import org.nokarin.horizonui.utils.McCompat;

import com.mojang.blaze3d.platform.NativeImage;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;

import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class GifDecoder {
    private static final int DEFAULT_DELAY_MS = 50;

    public static java.util.List<BackgroundRenderer.FrameSlot> decodeAll(InputStream stream) throws Exception {
        ImageReader reader = getGifReader();
        java.util.List<BackgroundRenderer.FrameSlot> frames = new java.util.ArrayList<>();
        try (ImageInputStream iis = openSeekable(stream)) {
            reader.setInput(iis);
            int count = reader.getNumImages(true);
            if (count <= 0) return frames;

            int w = 0, h = 0;
            for (int i = 0; i < count; i++) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedException();

                BufferedImage src = reader.read(i);
                if (i == 0) { w = src.getWidth(); h = src.getHeight(); }

                NativeImage img = toNativeImage(src, w, h);
                src.flush();
                img = ImageUtils.limitBackgroundSize(img);

                int delay = readDelay(reader.getImageMetadata(i));
                frames.add(new BackgroundRenderer.FrameSlot(img, delay));
            }
        } finally {
            reader.dispose();
        }
        return frames;
    }

    public static NativeImage decodeFirstFrame(InputStream stream) {
        ImageReader reader = getGifReader();
        try (ImageInputStream iis = openSeekable(stream)) {
            reader.setInput(iis, true, true);
            BufferedImage src = reader.read(0);
            NativeImage img = toNativeImage(src, src.getWidth(), src.getHeight());
            src.flush();
            return img;
        } catch (Exception e) {
            Constants.LOG.error("GIF first-frame decode failed");
            return null;
        } finally {
            reader.dispose();
        }
    }

    private static ImageInputStream openSeekable(InputStream stream) throws IOException {
        if (stream instanceof ByteArrayInputStream) {
            return ImageIO.createImageInputStream(stream);
        }
        return ImageIO.createImageInputStream(new ByteArrayInputStream(stream.readAllBytes()));
    }

    private static ImageReader getGifReader() {
        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("gif");
        if (!readers.hasNext()) throw new IllegalStateException("No GIF ImageReader in this JVM");
        return readers.next();
    }

    private static NativeImage toNativeImage(BufferedImage src, int w, int h) {
        NativeImage img = new NativeImage(w, h, false);
        int[] px = new int[w * h];
        src.getRGB(0, 0, w, h, px, 0, w);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                McCompat.setPixel(img, x, y, px[y * w + x]);
            }
        }
        return img;
    }

    private static int readDelay(IIOMetadata meta) {
        if (meta == null) return DEFAULT_DELAY_MS;
        try {
            Node root = meta.getAsTree("javax_imageio_gif_image_1.0");
            NodeList ch = root.getChildNodes();
            for (int i = 0; i < ch.getLength(); i++) {
                Node c = ch.item(i);
                if ("GraphicControlExtension".equals(c.getNodeName())) {
                    NamedNodeMap a = c.getAttributes();
                    Node dn = a.getNamedItem("delayTime");
                    if (dn != null) {
                        int centis = Integer.parseInt(dn.getNodeValue());
                        return centis <= 1 ? 100 : centis * 10;
                    }
                }
            }
        } catch (Exception ignored) {}
        return DEFAULT_DELAY_MS;
    }
}