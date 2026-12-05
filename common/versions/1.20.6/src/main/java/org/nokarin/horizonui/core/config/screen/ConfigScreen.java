/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.config.screen;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.gui.button.ImageButton;
import org.nokarin.horizonui.core.gui.button.TextButton;
import org.nokarin.horizonui.core.gui.slider.ConfigSlider;
import org.nokarin.horizonui.core.gui.widget.AnimatedWidget;
import org.nokarin.horizonui.core.background.Background;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ConfigScreen extends Screen {
	private static final Minecraft client = Minecraft.getInstance();
	private final Screen parent;
	private int selectedBackgroundIndex = 0;
	private List<String> animatedBackgrounds;
	private static final int BUTTON_WIDTH = 200;
	private static final int BUTTON_HEIGHT = 20;
	private static final int PADDING = 10;
	private static final float PREVIEW_WIDTH_RATIO = 0.4f;
	private static final float PREVIEW_HEIGHT_RATIO = 0.4f;
	private static final float CAROUSEL_RADIUS = 400f;
	private float currentRotation = 0f;
	private float targetRotation = 0f;
	private final long startTime;

	ResourceLocation BACK_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/back_icon.png");
	ResourceLocation NEXT_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/next_icon.png");
	ResourceLocation PREV_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/prev_icon.png");

	public ConfigScreen(Screen parent) {
		super(Component.literal("Background Settings"));
		this.parent = parent;
		this.startTime = System.currentTimeMillis();
	}

	@Override
	protected void init() {
		animatedBackgrounds = getAvailableAnimatedBackgrounds();
		if (!animatedBackgrounds.contains("default")) {
			animatedBackgrounds.add("default");
		}

		int backSize = Math.min(16, height / 20);
		this.addRenderableWidget(new AnimatedWidget(new ImageButton(PADDING, PADDING, backSize, backSize,
				BACK_ICON_TEXTURE, button -> client.setScreen(parent),
				Component.translatable("nekoui.config.back")), AnimatedWidget.Direction.LEFT));

		int previewWidth = (int)(width * PREVIEW_WIDTH_RATIO);
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		int navButtonSize = Math.min(16, width / 15);

		this.addRenderableWidget(new AnimatedWidget(new ImageButton(
				centerX - previewWidth / 2 - navButtonSize - PADDING * 2,
				centerY - navButtonSize / 4,
				navButtonSize, navButtonSize,
				PREV_ICON_TEXTURE,
				button -> switchBackground(-1),
				Component.translatable("nekoui.config.prev")), AnimatedWidget.Direction.LEFT));

		this.addRenderableWidget(new AnimatedWidget(new ImageButton(
				centerX + previewWidth / 2 + PADDING * 2,
				centerY - navButtonSize / 4,
				navButtonSize, navButtonSize,
				NEXT_ICON_TEXTURE,
				button -> switchBackground(1),
				Component.translatable("nekoui.config.next")), AnimatedWidget.Direction.RIGHT));

		this.addRenderableWidget(new ConfigSlider(
				width / 2 - BUTTON_WIDTH / 2,
				height - BUTTON_HEIGHT * 2 - PADDING * 3,
				BUTTON_WIDTH,
				BUTTON_HEIGHT,
				1, 60,
				Config.getInstance().getBackgroundFrame(),
				val -> {
					Config.getInstance().setBackgroundFrame(val);
					Config.getInstance().save();
				}
		));

		int buttonWidth = Math.min(BUTTON_WIDTH, width - PADDING * 4);
		this.addRenderableWidget(new TextButton(
				width / 2 - buttonWidth / 2,
				height - BUTTON_HEIGHT - PADDING * 2,
				buttonWidth,
				BUTTON_HEIGHT,
				Component.translatable("nekoui.config.background.apply"),
				button -> {
					String selected = animatedBackgrounds.get(selectedBackgroundIndex);
					Config.getInstance().setBackground(selected);
					Config.getInstance().save();
					client.setScreen(parent);
				},
				TextButton.TextAlign.CENTER
		));

		String currentBg = Config.getInstance().getBackground();
		selectedBackgroundIndex = Math.max(0, animatedBackgrounds.indexOf(currentBg));
		targetRotation = selectedBackgroundIndex * (360f / Math.max(1, animatedBackgrounds.size()));
		currentRotation = targetRotation;
	}

	private void switchBackground(int delta) {
		if (animatedBackgrounds.isEmpty()) return;
		selectedBackgroundIndex = (selectedBackgroundIndex + delta + animatedBackgrounds.size()) % animatedBackgrounds.size();
		targetRotation = selectedBackgroundIndex * (360f / animatedBackgrounds.size());
	}

	private List<String> getAvailableAnimatedBackgrounds() {
		List<String> validBackgrounds = new ArrayList<>();
		String[] backgrounds = Background.getAvailableBackgrounds();

		for (String name : backgrounds) {
			ResourceLocation[] frames = Background.loadAnimatedFramePaths(name);
			if (frames != null && frames.length > 0) {
				validBackgrounds.add(name);
			}
		}

		return validBackgrounds;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		if (!animatedBackgrounds.isEmpty()) {
			float angleStep = 360f / animatedBackgrounds.size();

			for (int i = 0; i < animatedBackgrounds.size(); i++) {
				float angle = (float) Math.toRadians(i * angleStep - currentRotation);
				float x = centerX + (float) Math.sin(angle) * CAROUSEL_RADIUS;
				float z = (float) Math.cos(angle) * CAROUSEL_RADIUS;
				float scale = 0.5f + 0.5f * (z + CAROUSEL_RADIUS) / (2 * CAROUSEL_RADIUS);

				if (z > 0) {
					int previewWidth = (int)(width * PREVIEW_WIDTH_RATIO * scale);
					int previewHeight = (int)(height * PREVIEW_HEIGHT_RATIO * scale);
					int previewX = (int)x - previewWidth/2;
					int previewY = centerY - previewHeight/2;

					if (mouseX >= previewX && mouseX <= previewX + previewWidth &&
							mouseY >= previewY && mouseY <= previewY + previewHeight) {
						selectedBackgroundIndex = i;
						targetRotation = i * angleStep;
						return true;
					}
				}
			}
		}

		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public void tick() {
		super.tick();

		float rotationDiff = targetRotation - currentRotation;
		if (Math.abs(rotationDiff) > 0.01f) {
			currentRotation += rotationDiff * 0.15f;
		}
	}

	@Override
	public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		graphics.fillGradient(0, 0, width, height, 0xDD000000, 0xEE000000);

		if (animatedBackgrounds.isEmpty()) return;

		int centerX = this.width / 2;
		int centerY = this.height / 2;
		float angleStep = 360f / animatedBackgrounds.size();

		List<PreviewItem> previewItems = new ArrayList<>();

		for (int i = 0; i < animatedBackgrounds.size(); i++) {
			float angle = (float) Math.toRadians(i * angleStep - currentRotation);
			float x = centerX + (float) Math.sin(angle) * CAROUSEL_RADIUS;
			float z = (float) Math.cos(angle) * CAROUSEL_RADIUS;

			previewItems.add(new PreviewItem(i, x, z));
		}

		previewItems.sort((a, b) -> Float.compare(a.z, b.z));

		for (PreviewItem item : previewItems) {
			float scale = 0.5f + 0.5f * (item.z + CAROUSEL_RADIUS) / (2 * CAROUSEL_RADIUS);
			float previewScaleFactor = 0.6f;
			int previewWidth = (int)(width * PREVIEW_WIDTH_RATIO * scale * previewScaleFactor);
			int previewHeight = (int)(height * PREVIEW_HEIGHT_RATIO * scale * previewScaleFactor);
			int previewX = (int)item.x - previewWidth / 2;
			int previewY = centerY - previewHeight / 2 - 60;

			if (item.z > 0) {
				String currentBg = animatedBackgrounds.get(item.index);
				ResourceLocation[] frames = Background.loadAnimatedFramePaths(currentBg);

				if (frames != null && frames.length > 0) {
					float alpha = (item.z + CAROUSEL_RADIUS) / (2 * CAROUSEL_RADIUS);

					if (item.index == selectedBackgroundIndex) {
						float time = (System.currentTimeMillis() - startTime) / 1000.0f;
						int borderColor = 0xFF000000 | ((int)(Math.sin(time * 2) * 32 + 223) << 16)
								| ((int)(Math.sin(time * 2 + 2) * 32 + 223) << 8)
								| (int)(Math.sin(time * 2 + 4) * 32 + 223);

						graphics.fill(previewX - 2, previewY - 2,
								previewX + previewWidth + 2, previewY + previewHeight + 2,
								borderColor);
					} else {
						graphics.fill(previewX - 2, previewY - 2,
								previewX + previewWidth + 2, previewY + previewHeight + 2,
								0xFF222222);
					}

					graphics.fill(previewX, previewY,
							previewX + previewWidth, previewY + previewHeight,
							0xFF2C2C2C);

                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
                    RenderSystem.setShaderTexture(0, frames[0]);
                    graphics.blit(frames[0], previewX, previewY, 0, 0,
                            previewWidth, previewHeight, previewWidth, previewHeight);
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

					if (item.index == selectedBackgroundIndex) {
                        int nameWidth = font.width(currentBg.toUpperCase());
						graphics.drawString(font, currentBg.toUpperCase(),
								previewX + (previewWidth - nameWidth) / 2,
								previewY + previewHeight + 10,
								0xFFFFFF);
					}
				}
			}
		}

		String title = Constants.TRANSLATOR.translate("nekoui.config.title");
		int titleWidth = font.width(title);
		graphics.drawString(font, title, (width - titleWidth) / 2, PADDING * 2, 0xFFFFFF);
	}

	@Override
	public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(graphics, mouseX, mouseY, partialTicks);
		super.render(graphics, mouseX, mouseY, partialTicks);
	}

	private record PreviewItem(int index, float x, float z) { }
}