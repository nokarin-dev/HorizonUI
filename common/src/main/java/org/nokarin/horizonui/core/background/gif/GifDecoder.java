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
                int c = px[y * w + x];
                int abgr = (c & 0xFF00FF00) | ((c & 0xFF) << 16) | ((c >> 16) & 0xFF);
                McCompat.setPixel(img, x, y, abgr);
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