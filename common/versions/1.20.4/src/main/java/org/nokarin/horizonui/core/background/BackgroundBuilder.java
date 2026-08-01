/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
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
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official HorizonUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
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
