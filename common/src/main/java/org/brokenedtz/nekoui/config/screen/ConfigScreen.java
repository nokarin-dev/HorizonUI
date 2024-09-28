/**
 * All Rights Reserved
 * <p>
 * Copyright © 2024 by SIT Community. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to brokenedtz.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Publicly displaying, performing, or broadcasting the Project;
 *    c. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project;
 *    d. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    e. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    f. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    g. Re-publishing, uploading, or making the Project available to the public in any form without the express written permission of the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain.
 * <p>
 * 5. No Affiliation:
 *    The Project is not affiliated, associated, authorized, endorsed by, or in any way officially connected with Nexon, NAT GAMES, Yostar, or any of their subsidiaries or affiliates. The names Nexon, NAT GAMES, Yostar, as well as related names, marks, emblems, and images, are registered trademarks of their respective owners.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This Agreement is effective until terminated. Your rights under this Agreement will terminate automatically without notice from the Author if You fail to comply with any term(s) of this Agreement. Upon termination, You must cease all use of the Project and destroy all copies, full or partial, of the Project.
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
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.brokenedtz.nekoui.config.screen;

import org.brokenedtz.nekoui.client.background.BackgroundBuilder;
import org.brokenedtz.nekoui.client.gui.button.IconButton;
import org.brokenedtz.nekoui.config.Config;
import org.brokenedtz.nekoui.core.Constants;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.NotNull;

public class ConfigScreen extends Screen {
	private static final ResourceLocation BACK_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/back_icon.png");
	private static final ResourceLocation LEFT_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/left.png");
	private static final ResourceLocation RIGHT_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/right.png");
	private static final ResourceLocation RESET_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/reset.png");
	private final Screen parent;
	private Constants.Background selectedBackground;
	private int currentIndex;

	public ConfigScreen(Screen parent) {
		super(Component.literal("NekoUI Config"));
		this.parent = parent;
		this.selectedBackground = Config.getInstance().background;
		this.currentIndex = selectedBackground.ordinal();
	}

	@Override
	protected void init() {
		int screenWidth = this.width;
		int buttonX = screenWidth - 35;
		int buttonY = 0;

		int buttonWidth = 100;
		int x = (this.width / 2) - (buttonWidth / 2);

		// back button
		this.addRenderableWidget(new IconButton(
				5, buttonY + 4, 20, 16, BACK_ICON_TEXTURE, 20, 16, Component.empty(),
				button -> {
					this.minecraft.setScreen(parent);
				}, true,  false, 0, 0));

		// left background button
		this.addRenderableWidget(new IconButton(
				x - 40, buttonY + 60, 20, 16, LEFT_ICON_TEXTURE, 20, 16, Component.empty(),
				button -> {
					if (currentIndex > 0) {
						currentIndex--;
						selectedBackground = Constants.Background.values()[currentIndex];
						Config.getInstance().background = selectedBackground;
						Config.getInstance().save();
						BackgroundBuilder.selectBackground(selectedBackground);
					}
				}, true,  false, 0, 0));

		// right background button
		this.addRenderableWidget(new IconButton(
				x + 120, buttonY + 60, 20, 16, RIGHT_ICON_TEXTURE, 20, 16, Component.empty(),
				button -> {
					if (currentIndex < Constants.Background.values().length - 1) {
						currentIndex++;
						selectedBackground = Constants.Background.values()[currentIndex];
						Config.getInstance().background = selectedBackground;
						Config.getInstance().save();
						BackgroundBuilder.selectBackground(selectedBackground);
					}
				}, true,  false, 0, 0));

		// reset button
		this.addRenderableWidget(new IconButton(
				x + 38, buttonY + 120, 20, 25, RESET_ICON_TEXTURE, 20, 25, Component.empty(),
				button -> {
					selectedBackground = Constants.Background.STATIC;
					Config.getInstance().background = selectedBackground;
					Config.getInstance().save();
					BackgroundBuilder.selectBackground(selectedBackground);
				}, true,  false, 0, 0));
	}

	@Override
	public void renderBackground(@NotNull GuiGraphics graphics) {
		RenderSystem.setShaderTexture(0, new ResourceLocation(Constants.Background.STATIC.getFramePaths()[0]));
		RenderSystem.setShaderColor(0.5F, 0.5F, 0.5F, 1.0F);
		graphics.blit(new ResourceLocation(Constants.Background.STATIC.getFramePaths()[0]), 0, 0, 0, 0, width, height, width, height);
	}

	@Override
	public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		int screenHeight = 25;
		int screenWidth = this.width;
		int lineColor = 0xCC000000;

		this.renderBackground(graphics);

		// headline
		graphics.fill(0, 0, screenWidth, screenHeight, lineColor);

		graphics.pose().pushPose();
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

		// background selector
		int buttonWidth = 100;
		int buttonHeight = 55;
		int x = (this.width / 2) - (buttonWidth / 2);
		int y = (this.height / 2) - (buttonHeight / 2);
		int backgroundY = 40;

		graphics.blit(new ResourceLocation(selectedBackground.getFramePaths()[0]), x, backgroundY, 0 , 0, buttonWidth, buttonHeight, buttonWidth, buttonHeight);

		// Border around the selector
		int borderColor = 0xFFAAAAAA;
		int borderWidth = (int) 1.5;

		// Top border
		graphics.fill(x - borderWidth, backgroundY - borderWidth, x + buttonWidth + borderWidth, backgroundY, borderColor);
		// Bottom border
		graphics.fill(x - borderWidth, backgroundY + buttonHeight, x + buttonWidth + borderWidth, backgroundY + buttonHeight + borderWidth, borderColor);
		// Left border
		graphics.fill(x - borderWidth, backgroundY, x, backgroundY + buttonHeight, borderColor);
		// Right border
		graphics.fill(x + buttonWidth, backgroundY, x + buttonWidth + borderWidth, backgroundY + buttonHeight, borderColor);

		graphics.pose().popPose();

		super.render(graphics, mouseX, mouseY, partialTicks);
	}
}
