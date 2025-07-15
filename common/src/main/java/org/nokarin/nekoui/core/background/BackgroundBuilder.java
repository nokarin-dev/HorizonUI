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
package org.nokarin.nekoui.core.background;

import org.nokarin.nekoui.core.utils.PerformanceDetector;
import org.nokarin.nekoui.utils.GameUtils;
import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.core.background.cache.BackgroundCache;
import org.nokarin.nekoui.core.config.Config;

import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;

import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;

import java.util.TimerTask;
import java.util.Timer;

public class BackgroundBuilder extends TitleScreen {
	public static String selectedBackground = Config.getInstance().getBackground();

	private static Timer animationTimer;
	private static int currentFrame = 0;
	private static final long FRAME_DURATION = 1000 / Config.getInstance().getBackgroundFrame();
	private static Background cachedBackground;

	static {
		if (Config.getInstance().isAutoDetectPerformance() && PerformanceDetector.isLowSpecSystem()) {
			Config.getInstance().setLowQualityMode(true);
			Constants.LOG.info("Low-end system detected. Automatically enabled lowQualityMode (static background only).");
		}

		selectBackground(selectedBackground);
		if (!Config.getInstance().isLowQualityMode()) startFrameTimer();
	}

	public static void selectBackground(@NotNull String background) {
		selectedBackground = background;
		currentFrame = 0;
		cachedBackground = loadBackground(background);
	}

	private static Background loadBackground(String name) {
		ResourceLocation[] frames = Background.loadAnimatedFramePaths(name);
		if (frames != null && frames.length > 0) {
			return new Background.AnimatedBackground(name, frames);
		}
		return new Background.DefaultBackground();
	}

	public static Background getBackground() {
		return cachedBackground;
    }

	private static void startFrameTimer() {
		if (animationTimer != null) return;
		animationTimer = new Timer();
		animationTimer.scheduleAtFixedRate(new TimerTask() {
			@Override
			public void run() {
				updateFrame();
			}
		}, 0, FRAME_DURATION);
	}

	private static void stopFrameTimer() {
		if (animationTimer != null) {
			animationTimer.cancel();
			animationTimer = null;
		}
	}

	private static void updateFrame() {
		if (!GameUtils.getMinecraft().isWindowActive()) return;

		if (cachedBackground != null && cachedBackground.isAnimated()) {
			currentFrame = (currentFrame + 1) % cachedBackground.getFramePaths().length;
		}
	}

	@Override
	public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		if (cachedBackground == null || cachedBackground.getFramePaths().length == 0) {
			selectBackground(selectedBackground);
		}

		renderBackground(graphics, this.width, this.height);
		super.render(graphics, mouseX, mouseY, partialTicks);
	}

	public static void renderBackground(@NotNull GuiGraphics graphics, int width, int height) {
		if (cachedBackground == null) return;
		ResourceLocation[] frames = cachedBackground.getFramePaths();
		if (frames.length == 0) return;

		int frameIndex = Config.getInstance().isLowQualityMode() ? 0 : currentFrame;
		ResourceLocation registeredId = BackgroundCache.registerTexture(frames[frameIndex]);
		if (registeredId == null) return;

		// Render background image
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.setShaderTexture(0, registeredId);
		graphics.blit(registeredId, 0, 0, 0, 0, width, height, width, height);
	}

	@Override
	public void removed() {
		super.removed();
		stopFrameTimer();
		BackgroundCache.clear();
	}
}
