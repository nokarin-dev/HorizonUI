/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.background.cache;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.utils.ImageUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class BackgroundCache {
    private static final Map<ResourceLocation, CachedTexture> textureCache = new HashMap<>();
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("png", "jpg", "jpeg");

    public static ResourceLocation registerTexture(ResourceLocation location) {
        if (!isSupportedFormat(location.getPath())) {
            Constants.LOG.error("Unsupported image format: " + location);
            return null;
        }

        if (textureCache.containsKey(location)) {
            return textureCache.get(location).registeredId;
        }

        try (InputStream stream = Minecraft.getInstance().getResourceManager().getResource(location).orElseThrow().open()) {
            DynamicTexture texture = new DynamicTexture(ImageUtils.loadNativeImage(stream, location.getPath()));

            ResourceLocation registeredId = Minecraft.getInstance().getTextureManager()
                    .register("nekoui_bg/" + location.getNamespace() + "/" +
                                    location.getPath().replace('/', '_').replace('.', '_'),
                            texture);

            textureCache.put(location, new CachedTexture(texture, registeredId));
            return registeredId;
        } catch (Exception e) {
            Constants.LOG.error("Failed to load background frame: " + location);
            Constants.LOG.printStackTrace(e, "Background:", "Please enable verbose mode to view more details.");
            return null;
        }
    }

    public static ResourceLocation[] preloadAndRegister(ResourceLocation[] locations) {
        ResourceLocation[] registeredIds = new ResourceLocation[locations.length];
        for (int i = 0; i < locations.length; i++) {
            registeredIds[i] = registerTexture(locations[i]);
        }
        return registeredIds;
    }

    public static ResourceLocation getRegisteredId(ResourceLocation location) {
        CachedTexture cached = textureCache.get(location);
        return cached != null ? cached.registeredId : null;
    }

    private static boolean isSupportedFormat(String path) {
        String lower = path.toLowerCase();
        return SUPPORTED_EXTENSIONS.stream().anyMatch(lower::endsWith);
    }

    public static void clear() {
        for (CachedTexture cached : textureCache.values()) {
            cached.texture.close();
        }
        textureCache.clear();
    }

    public static int getCacheSize() {
        return textureCache.size();
    }

    private record CachedTexture(DynamicTexture texture, ResourceLocation registeredId) { }
}
