/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.background;

import org.nokarin.horizonui.core.background.cache.BackgroundCache;
import org.nokarin.horizonui.core.config.Config;

import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.NotNull;

public class BackgroundBuilder extends TitleScreen {
	private static Background currentBackground;
	private static int currentFrame = 0;
	private static long lastFrameTime = 0;

	static {
		String configBg = Config.getInstance().getBackground();
		selectBackground(configBg != null ? configBg : "default");
	}

	public static void selectBackground(@NotNull String background) {
		if (background.isEmpty()) {
			background = "default";
		}

		ResourceLocation[] frames = Background.loadAnimatedFramePaths(background);

		if (frames == null || frames.length == 0) {
			currentBackground = new Background.DefaultBackground();
		} else if (frames.length == 1) {
			currentBackground = new Background(background, frames);
		} else {
			currentBackground = new Background.AnimatedBackground(background, frames);
		}

		currentFrame = 0;
		lastFrameTime = System.currentTimeMillis();
    }

	public static Background getBackground() {
		if (currentBackground == null) {
			currentBackground = new Background.DefaultBackground();
		}

		if (currentBackground.isAnimated()) {
			updateFrame();
		}

		return currentBackground;
	}

	public static String getBackgroundPath() {
		if (currentBackground == null) {
			return "background/default";
		}
		return "background/" + currentBackground.getName().toLowerCase();
	}


	public static ResourceLocation getCurrentFrame() {
		if (currentBackground == null) {
			currentBackground = new Background.DefaultBackground();
		}

		ResourceLocation[] frames = currentBackground.getFramePaths();
		if (frames == null || frames.length == 0) {
			return new Background.DefaultBackground().getFramePaths()[0];
		}

		if (currentBackground.isAnimated()) {
			updateFrame();
		}

		return frames[currentFrame];
	}

	public static ResourceLocation[] getAllFrames() {
		if (currentBackground == null) {
			currentBackground = new Background.DefaultBackground();
		}
		return currentBackground.getFramePaths();
	}

	public static String getBackgroundName() {
		if (currentBackground == null) {
			return "default";
		}
		return currentBackground.getName();
	}

	public static boolean isAnimated() {
		return currentBackground != null && currentBackground.isAnimated();
	}

	public static int getCurrentFrameIndex() {
		return currentFrame;
	}

	public static int getFrameCount() {
		if (currentBackground == null) {
			return 1;
		}
		ResourceLocation[] frames = currentBackground.getFramePaths();
		return frames != null ? frames.length : 1;
	}

	private static void updateFrame() {
		long currentTime = System.currentTimeMillis();
		int frameDelay = 1000 / Config.getInstance().getBackgroundFrame();

		if (currentTime - lastFrameTime >= frameDelay) {
			ResourceLocation[] frames = currentBackground.getFramePaths();
			currentFrame = (currentFrame + 1) % frames.length;
			lastFrameTime = currentTime;
		}
	}

	public static void reset() {
		currentBackground = new Background.DefaultBackground();
		currentFrame = 0;
		lastFrameTime = System.currentTimeMillis();
	}

	public static void forceNextFrame() {
		if (currentBackground != null && currentBackground.isAnimated()) {
			ResourceLocation[] frames = currentBackground.getFramePaths();
			currentFrame = (currentFrame + 1) % frames.length;
			lastFrameTime = System.currentTimeMillis();
		}
	}

	@Override
	public void removed() {
		super.removed();
	}

	public static void shutdown() {
		BackgroundCache.clear();
	}
}
