/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the NekoUI project.
 * <p>
 * ---
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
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
 *    NekoUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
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
 * 14. Contributor Exception
 *    This section applies only to the repository "NekoUI-Resources".
 * <p>
 *    a. You may contribute original assets to the `assets/` folder, such as translation files or UI variants.
 *    b. All contributions must be:
 *       - Free of third-party rights
 *       - Non-commercial
 *       - Compatible with the format and structure of the repository
 *    c. By submitting content, You agree that:
 *       - The Author has the right to use, modify, and publish your work as part of the Project
 *       - No compensation is owed beyond optional credit
 *    d. This section does **not** apply to the main NekoUI codebase or other repositories.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.core.config.screen;

import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.core.config.Config;
import org.nokarin.nekoui.core.gui.button.ImageButton;
import org.nokarin.nekoui.core.gui.button.TextButton;
import org.nokarin.nekoui.core.gui.slider.ConfigSlider;
import org.nokarin.nekoui.core.gui.widget.AnimatedWidget;
import org.nokarin.nekoui.core.background.Background;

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

	ResourceLocation BACK_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/back_icon.png");
	ResourceLocation NEXT_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/next_icon.png");
	ResourceLocation PREV_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/prev_icon.png");

	public ConfigScreen(Screen parent) {
		super(Component.literal("Background Settings"));
		this.parent = parent;
		this.startTime = System.currentTimeMillis();
	}

	@Override
	protected void init() {
		animatedBackgrounds = getAvailableAnimatedBackgrounds();
		if (!animatedBackgrounds.contains("default")) {
			animatedBackgrounds.addFirst("default");
		}

		// Back button
		int backSize = Math.min(16, height / 20);
		this.addRenderableWidget(new AnimatedWidget(new ImageButton(PADDING, PADDING, backSize, backSize,
				BACK_ICON_TEXTURE, button -> client.setScreen(parent),
				Component.translatable("nekoui.config.back")), AnimatedWidget.Direction.LEFT));

		// Calculate preview dimensions for navigation button positioning
		int previewWidth = (int)(width * PREVIEW_WIDTH_RATIO);
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		// Navigation buttons
		int navButtonSize = Math.min(16, width / 15);

		// Previous butto
		this.addRenderableWidget(new AnimatedWidget(new ImageButton(
				centerX - previewWidth / 2 - navButtonSize - PADDING * 2,
				centerY - navButtonSize / 4,
				navButtonSize, navButtonSize,
				PREV_ICON_TEXTURE,
				button -> switchBackground(-1),
				Component.translatable("nekoui.config.prev")), AnimatedWidget.Direction.LEFT));

		// Next button
		this.addRenderableWidget(new AnimatedWidget(new ImageButton(
				centerX + previewWidth / 2 + PADDING * 2,
				centerY - navButtonSize / 4,
				navButtonSize, navButtonSize,
				NEXT_ICON_TEXTURE,
				button -> switchBackground(1),
				Component.translatable("nekoui.config.next")), AnimatedWidget.Direction.RIGHT));

		// Background frame slider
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

		// Apply button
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

		// Initialize selected index based on current config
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
		// Handle preview clicking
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

		// Smooth rotation animation
		float rotationDiff = targetRotation - currentRotation;
		if (Math.abs(rotationDiff) > 0.01f) {
			currentRotation += rotationDiff * 0.15f;
		}
	}

	@Override
	public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		// Render dark overlay with gradient
		graphics.fillGradient(0, 0, width, height, 0xDD000000, 0xEE000000);

		if (animatedBackgrounds.isEmpty()) return;

		int centerX = this.width / 2;
		int centerY = this.height / 2;
		float angleStep = 360f / animatedBackgrounds.size();

		// Sort previews by Z for proper rendering order
		List<PreviewItem> previewItems = new ArrayList<>();

		for (int i = 0; i < animatedBackgrounds.size(); i++) {
			float angle = (float) Math.toRadians(i * angleStep - currentRotation);
			float x = centerX + (float) Math.sin(angle) * CAROUSEL_RADIUS;
			float z = (float) Math.cos(angle) * CAROUSEL_RADIUS;

			previewItems.add(new PreviewItem(i, x, z));
		}

		// Sort by Z (depth) for proper rendering
		previewItems.sort((a, b) -> Float.compare(a.z, b.z));

		// Render previews
		for (PreviewItem item : previewItems) {
			float scale = 0.5f + 0.5f * (item.z + CAROUSEL_RADIUS) / (2 * CAROUSEL_RADIUS);
			float previewScaleFactor = 0.6f;
			int previewWidth = (int)(width * PREVIEW_WIDTH_RATIO * scale * previewScaleFactor);
			int previewHeight = (int)(height * PREVIEW_HEIGHT_RATIO * scale * previewScaleFactor);
			int previewX = (int)item.x - previewWidth / 2;
			int previewY = centerY - previewHeight / 2 - 60;

			// Draw preview frame
			if (item.z > 0) {
				String currentBg = animatedBackgrounds.get(item.index);
				ResourceLocation[] frames = Background.loadAnimatedFramePaths(currentBg);

				if (frames != null && frames.length > 0) {
					// Calculate alpha based on Z position
					float alpha = (item.z + CAROUSEL_RADIUS) / (2 * CAROUSEL_RADIUS);

					// Draw border with animation
					if (item.index == selectedBackgroundIndex) {
						float time = (System.currentTimeMillis() - startTime) / 1000.0f;
						int borderColor = 0xFF000000 | ((int)(Math.sin(time * 2) * 32 + 223) << 16)
								| ((int)(Math.sin(time * 2 + 2) * 32 + 223) << 8)
								| (int)(Math.sin(time * 2 + 4) * 32 + 223);

						graphics.fill(previewX - 2, previewY - 2,
								previewX + previewWidth + 2, previewY + previewHeight + 2,
								borderColor);
					} else {
						// Draw neutral border
						graphics.fill(previewX - 2, previewY - 2,
								previewX + previewWidth + 2, previewY + previewHeight + 2,
								0xFF222222);
					}

					// Draw preview background
					graphics.fill(previewX, previewY,
							previewX + previewWidth, previewY + previewHeight,
							0xFF2C2C2C);

                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
                    RenderSystem.setShaderTexture(0, frames[0]);
                    graphics.blit(frames[0], previewX, previewY, 0, 0,
                            previewWidth, previewHeight, previewWidth, previewHeight);
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

					// Draw name if it's the selected preview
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

		// Draw title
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