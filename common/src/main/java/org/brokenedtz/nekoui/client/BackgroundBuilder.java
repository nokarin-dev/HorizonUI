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
package org.brokenedtz.nekoui.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.brokenedtz.nekoui.config.Config.Background;
import org.brokenedtz.nekoui.core.Constants;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class BackgroundBuilder extends TitleScreen {
    public static Background selectedBackground = Background.MIYU;
    private static boolean isMusicPaused = false;

    private static int currentFrame = 0;
    private static long FRAME_DELAY = 33;

    private static Timer animationTimer;
    private static int frameCount;
    private static List<String> framePaths = new ArrayList<>();

    public static void selectBackground(@NotNull Background background) {
        selectedBackground = background;
        changeMusic(background.getMusicKey());
        framePaths = loadFramePaths(getFolderPath(background));
        frameCount = framePaths.size();
        currentFrame = 0;
        resetAnimationTimer();
    }

    private static void resetAnimationTimer() {
        if (animationTimer != null) {
            animationTimer.cancel();
        }
        animationTimer = new Timer(true);
        animationTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                currentFrame = (currentFrame + 1) % frameCount;
            }
        }, FRAME_DELAY, FRAME_DELAY);
    }

    private static @NotNull String getFolderPath(@NotNull Background background) {
        return String.format("assets/nekoui/background/%s", background.name().toLowerCase());
    }

    private static @NotNull List<String> loadFramePaths(String folderPath) {
        File folder = new File(folderPath);
        List<String> paths = new ArrayList<>();
        if (folder.isDirectory()) {
            File[] subfolders = folder.listFiles(File::isDirectory);
            if (subfolders != null) {
                for (File subfolder : subfolders) {
                    File[] files = subfolder.listFiles((dir, name) -> name.matches(".*\\d+\\.png"));
                    if (files != null) {
                        for (File file : files) {
                            paths.add(file.getPath());
                        }
                    }
                }
            }
        }
        return paths;
    }

    public static void changeMusic(String musicKey) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getSoundManager().stop();
        minecraft.getSoundManager().play(SimpleSoundInstance.forMusic(SoundEvent.createVariableRangeEvent(new ResourceLocation(musicKey))));
        isMusicPaused = false;
    }

    public static void stopMusic() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getSoundManager().stop();
        isMusicPaused = false;
    }

    public static void pauseMusic() {
        if (!isMusicPaused) {
            Minecraft.getInstance().getSoundManager().pause();
            isMusicPaused = true;
        }
    }

    public static void resumeMusic() {
        if (isMusicPaused) {
            Minecraft.getInstance().getSoundManager().resume();
            isMusicPaused = false;
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    public static void renderBackground(GuiGraphics graphics, int width, int height) {
        if (framePaths.isEmpty()) {
            Constants.LOG.error("No frame paths found for the background.");
            RenderSystem.setShaderTexture(0, new ResourceLocation(selectedBackground.getPath()));
            graphics.blit(new ResourceLocation(selectedBackground.getPath()), 0, 0, 0, 0, width, height, width, height);
            return;
        }
        String framePath = framePaths.get(currentFrame);
        try {
            RenderSystem.setShaderTexture(0, new ResourceLocation(framePath));
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.blit(new ResourceLocation(framePath), 0, 0, 0, 0, width, height, width, height);
        } catch (Exception e) {
            Constants.LOG.error("Error rendering background frame: " + e.getMessage());
            RenderSystem.setShaderTexture(0, new ResourceLocation(selectedBackground.getPath()));
            graphics.blit(new ResourceLocation(selectedBackground.getPath()), 0, 0, 0, 0, width, height, width, height);
        }
    }
}
