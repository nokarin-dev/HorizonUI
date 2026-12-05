/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.background;

import org.nokarin.horizonui.core.Constants;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Background {
    private final String name;
    private final ResourceLocation[] framePaths;

    private static final Pattern FRAME_NUMBER_PATTERN = Pattern.compile("(\\d+)");

    protected Background(String name, ResourceLocation[] framePaths) {
        this.name = name;
        this.framePaths = framePaths;
    }

    public String getName() {
        return name;
    }

    public ResourceLocation[] getFramePaths() {
        return framePaths;
    }

    public boolean isAnimated() {
        return framePaths.length > 1;
    }

    public static class DefaultBackground extends Background {
        public DefaultBackground() {
            super("DEFAULT", createFramePaths("background/default/default", 1));
        }
    }

    public static class AnimatedBackground extends Background {
        public AnimatedBackground(String name, ResourceLocation[] framePaths) {
            super(name, framePaths);
        }
    }

    public static ResourceLocation[] createFramePaths(String basePath, int frameCount) {
        ResourceLocation[] paths = new ResourceLocation[frameCount];
        for (int i = 0; i < frameCount; i++) {
            String path = basePath + (i + 1) + ".png";
            paths[i] = new ResourceLocation(Constants.MOD_NAMESPACE, path);
        }
        return paths;
    }

    public static String[] getAvailableBackgrounds() {
        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
        Set<String> backgrounds = new HashSet<>();

        resourceManager.listResources("background", location -> {
            String path = location.getPath().toLowerCase();
            return path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".jpeg");
        }).forEach((location, resource) -> {
            String path = location.getPath();
            String[] parts = path.split("/");
            if (parts.length >= 2) {
                String bgName = parts[1].toLowerCase();
                backgrounds.add(bgName);
            }
        });

        return backgrounds.toArray(new String[0]);
    }

    private static int extractFrameNumber(String filename) {
        Matcher matcher = FRAME_NUMBER_PATTERN.matcher(filename);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return Integer.MAX_VALUE;
            }
        }
        return Integer.MAX_VALUE;
    }

    public static ResourceLocation[] loadAnimatedFramePaths(String backgroundName) {
        if (backgroundName == null || backgroundName.isEmpty()) {
            Constants.LOG.warn("Background name is null or empty. Falling back to default background.");
            return new Background.DefaultBackground().getFramePaths();
        }

        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
        List<ResourceLocation> frameList = new ArrayList<>();

        String folder = "background/" + backgroundName.toLowerCase();

        resourceManager.listResources(folder, location -> {
            String path = location.getPath().toLowerCase();
            return path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".jpeg");
        }).forEach((location, resource) -> {
            if (location.getPath().startsWith(folder)) {
                String filename = location.getPath().substring(location.getPath().lastIndexOf('/') + 1);

                if (FRAME_NUMBER_PATTERN.matcher(filename).find()) {
                    frameList.add(location);
                }
            }
        });

        if (frameList.isEmpty()) {
            Constants.LOG.warn("No frames found in '%1$s'. Falling back to default background.", folder);
            return new Background.DefaultBackground().getFramePaths();
        }

        frameList.sort(Comparator.comparingInt(location -> {
            String filename = location.getPath().substring(location.getPath().lastIndexOf('/') + 1);
            return extractFrameNumber(filename);
        }));

        return frameList.toArray(new ResourceLocation[0]);
    }
}
