/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.background;

import org.nokarin.horizonui.core.config.Config;

import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import org.jetbrains.annotations.NotNull;

public class BackgroundBuilder extends TitleScreen {
	public static String selectedBackground = Config.getInstance().getBackground();

	static {
		BackgroundRenderer.selectBackground(selectedBackground);
	}

	public static void selectBackground(@NotNull String background) {
		selectedBackground = background;
		BackgroundRenderer.selectBackground(background);
	}

	public static boolean isUsingExtension() {
		return BackgroundRenderer.isUsingExtension();
	}

	public static String getCurrentBackgroundName() {
		return BackgroundRenderer.getActiveName();
	}

	@Override
	public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		renderAnimatedBackground(graphics, this.width, this.height, delta);
		super.extractRenderState(graphics, mouseX, mouseY, delta);
	}

	public static void renderAnimatedBackground(@NotNull GuiGraphicsExtractor graphics, int width, int height, float delta) {
		BackgroundRenderer.renderBackground(graphics, width, height, delta);
	}

	public static void renderFrozenBackground(@NotNull GuiGraphicsExtractor graphics, int width, int height) {
		BackgroundRenderer.renderFrozenFrame(graphics, width, height);
	}

	public static void renderStaticBackground(@NotNull GuiGraphicsExtractor graphics, int width, int height) {
		BackgroundRenderer.renderFrozenFrame(graphics, width, height);
	}

	public static void shutdown() {
		BackgroundRenderer.releaseAll();
	}
}