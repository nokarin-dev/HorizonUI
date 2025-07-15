/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 *    - "Background Assets" refers to visual background files (static or animated) used by the Project, whether bundled or provided separately via external resource packs.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project, excluding Background Assets;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    The Project is an independent creation and is not affiliated with, endorsed by, or associated with any third-party game, company, or brand. Any external assets (including custom backgrounds) created or used by users are the sole responsibility of their respective creators.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This License remains in effect as long as You follow all terms stated herein. If You violate any part of this License — including but not limited to modifying or redistributing the Project without permission — Your right to use the Project will be considered terminated. You must then immediately stop using the Project and delete all copies in your possession. Continued use or public distribution of the Project after your rights have been terminated will be considered a violation of copyright law and may result in reporting or legal action. The Author reserves the right to take appropriate action if the License is violated.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" and "AS AVAILABLE" without warranty of any kind, either express or implied, including but not limited to the implied warranties of merchantability, fitness for a particular purpose, or non-infringement. The Author does not warrant that the Project will meet Your requirements, operate without interruption, or be free of errors.
 * <p>
 * 9. Limitation of Liability:
 *    In no event shall the Author be liable for any damages whatsoever (including, without limitation, direct, indirect, incidental, consequential, special, or exemplary damages, or damages for loss of profits, revenue, data, or use) arising out of or in connection with the Project or this Agreement, whether in an action of contract, tort (including negligence), strict liability, or otherwise, even if advised of the possibility of such damages.
 * <p>
 * 10. Governing Law:
 *    This Agreement shall be governed by and construed in accordance with the laws of Indonesia, without regard to its conflict of laws principles. Any legal action or proceeding arising under this Agreement will be brought exclusively in the federal or state courts located in Indonesia.
 * <p>
 * 11. Entire Agreement:
 *    This Agreement constitutes the entire agreement between You and the Author regarding the use of the Project and supersedes all prior and contemporaneous written or oral agreements between You and the Author.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right, at its sole discretion, to modify or replace this Agreement at any time. If a revision is material, the Author will provide at least 30 days' notice prior to any new terms taking effect. What constitutes a material change will be determined at the Author’s sole discretion.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You are allowed to use and display the Project (including in screenshots, videos, and livestreams) for content creation purposes such as YouTube videos, Twitch streams, or similar, as long as the content is not monetizing the Project directly (e.g., charging access to the mod or using the mod as the main revenue driver).
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official NekoUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.core.config.screen;

import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.core.background.cache.BackgroundCache;
import org.nokarin.nekoui.core.config.Config;
import org.nokarin.nekoui.core.gui.button.ImageButton;
import org.nokarin.nekoui.core.gui.button.TextButton;
import org.nokarin.nekoui.core.gui.slider.ConfigSlider;
import org.nokarin.nekoui.core.gui.widget.AnimatedWidget;
import org.nokarin.nekoui.core.background.Background;

import net.minecraft.client.gui.components.EditBox;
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
	private EditBox frameField;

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

		// Toggle Low Quality Mode
		int qualityButtonWidth = Math.min(BUTTON_WIDTH, width - PADDING * 4);
		this.addRenderableWidget(new TextButton(
				width / 2 - qualityButtonWidth / 2,
				height - BUTTON_HEIGHT - PADDING * 8,
				qualityButtonWidth,
				BUTTON_HEIGHT,
				Component.translatable("nekoui.config.low.quality.mode")
						.append(" ")
						.append(
								Config.getInstance().isLowQualityMode()
										? Component.translatable("nekoui.config.low.quality.mode.enable")
										: Component.translatable("nekoui.config.low.quality.mode.disable")
						),
				button -> {
					Config.getInstance().setLowQualityMode(!(Config.getInstance().isLowQualityMode()));

					button.setMessage(
							Component.translatable("nekoui.config.low.quality.mode")
									.append(" ")
									.append(
											Config.getInstance().isLowQualityMode()
													? Component.translatable("nekoui.config.low.quality.mode.enable")
													: Component.translatable("nekoui.config.low.quality.mode.disable")
									)
					);

					Config.getInstance().save();
				},
				TextButton.TextAlign.CENTER
		));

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

					// Draw background preview fram
					ResourceLocation registeredId = BackgroundCache.registerTexture(frames[0]);
					if (registeredId == null) return;

					RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
					RenderSystem.setShaderTexture(0, registeredId);
					graphics.blit(registeredId, previewX, previewY, 0, 0,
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