/**
 * All Rights Reserved
 * <p>
 * Copyright © 2026 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the HorizonUI project.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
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
 *    HorizonUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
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
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.horizonui.core.config.screen;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.cache.BackgroundCache;
import org.nokarin.horizonui.core.config.Config;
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
	private static final int NAVBAR_WIDTH = 110;
	private static final int HEADER_HEIGHT = 30;
	private static final int PADDING = 12;
	private static final int ITEM_HEIGHT = 22;
	private static final int SECTION_GAP = 6;

	// Nav sections
	private static final int TAB_BACKGROUND = 0;
	private static final int TAB_PERFORMANCE = 1;
	private static final int TAB_UPDATER = 2;
	private static final String[] TAB_LABELS = {"Background", "Performance", "Updater"};

	private final Screen parent;
	private int activeTab = TAB_BACKGROUND;

	// Background tab
	private List<String> backgrounds = new ArrayList<>();
	private int selectedBgIndex = 0;
	private int bgScrollOffset = 0;
	private static final int BG_LIST_VISIBLE = 6;

	// Performance tab
	private int fpsValue;
	private boolean draggingFps = false;

	// Updater tab
	private boolean autoUpdater;

	// Hover tracking
	private int hoveredNavTab = -1;
	private int hoveredBgItem = -1;
	private boolean hoverApply = false;
	private boolean hoverBack = false;
	private boolean hoverUpdaterToggle = false;

	private static final Minecraft MC = Minecraft.getInstance();

	public ConfigScreen(Screen parent) {
		super(Component.literal("HorizonUI Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		backgrounds = loadBackgrounds();

		fpsValue = Config.getInstance().getBackgroundFrame();
		autoUpdater = Config.getInstance().getAutoUpdater();

		// Restore selected background
		String currentBg = Config.getInstance().getBackground();
		selectedBgIndex = Math.max(0, backgrounds.indexOf(currentBg));
		ensureBgVisible(selectedBgIndex);
	}

	private List<String> loadBackgrounds() {
		List<String> list = new ArrayList<>();
		list.add("default");
		for (String name : Background.getAvailableBackgrounds()) {
			if (!name.equals("default")) {
				ResourceLocation[] frames = Background.loadAnimatedFramePaths(name);
				if (frames != null && frames.length > 0) list.add(name);
			}
		}
		return list;
	}

	private void ensureBgVisible(int index) {
		if (index < bgScrollOffset) bgScrollOffset = index;
		if (index >= bgScrollOffset + BG_LIST_VISIBLE) bgScrollOffset = index - BG_LIST_VISIBLE + 1;
	}

	private int contentX() {
		return NAVBAR_WIDTH;
	}

	private int contentW() {
		return width - NAVBAR_WIDTH;
	}

	private int contentStartY() {
		return HEADER_HEIGHT + PADDING;
	}

	private int getPerformanceSliderY() {
		return contentStartY() + font.lineHeight + 8 + font.lineHeight + 8;
	}

	private int getPerformancePresetY() {
		return getPerformanceSliderY() + 24;
	}

	// Navbar tab rect
	private int navTabY(int tab) {
		return HEADER_HEIGHT + PADDING + tab * (ITEM_HEIGHT + SECTION_GAP);
	}

	private int sliderWidth() {
		return Math.min(contentW() - PADDING * 2, 200);
	}

	private int applyX() {
		return contentX() + PADDING;
	}

	private int applyY() {
		return height - PADDING - ITEM_HEIGHT;
	}

	private int applyW() {
		return 80;
	}

	private int backX() {
		return applyX() + applyW() + 6;
	}

	@Override
	public void render(@NotNull GuiGraphics g, int mx, int my, float pt) {
		renderBackground(g, mx, my, pt);

		// Background
		g.fill(0, 0, width, height, 0xFF0D0D0F);

		// Navbar panel
		g.fill(0, 0, NAVBAR_WIDTH, height, 0xFF141416);

		// Subtle right border
		g.fill(NAVBAR_WIDTH - 1, 0, NAVBAR_WIDTH, height, 0xFF2A2A2E);

		// Header stripe
		g.fill(0, 0, width, HEADER_HEIGHT, 0xFF101012);
		g.fill(0, HEADER_HEIGHT - 1, width, HEADER_HEIGHT, 0xFF2A2A2E);

		// Title
		g.drawString(font, Constants.MOD_NAME, PADDING, (HEADER_HEIGHT - font.lineHeight) / 2, 0xFFFFFFFF);

		// Mod version
		String ver = Constants.VERSION_ID + " " + Constants.VERSION_TYPE;
		int verW = font.width(ver);
		drawSmallString(g, ver, width - verW - PADDING, (HEADER_HEIGHT - 6) / 2, 0xFF555560);

		// Nav tabs
		for (int i = 0; i < TAB_LABELS.length; i++) {
			int ty = navTabY(i);
			boolean active = (i == activeTab);
			boolean hovered = (i == hoveredNavTab);

			if (active) {
				// Active indicator bar
				g.fill(0, ty, 2, ty + ITEM_HEIGHT, 0xFF7B9FFF);
				g.fill(2, ty, NAVBAR_WIDTH - 1, ty + ITEM_HEIGHT, 0xFF1E1E28);
			} else if (hovered) {
				g.fill(0, ty, NAVBAR_WIDTH - 1, ty + ITEM_HEIGHT, 0xFF191921);
			}

			int textColor = active ? 0xFFDDDDFF : hovered ? 0xFFAAAAAA : 0xFF666672;
			g.drawString(font, TAB_LABELS[i], PADDING + 6, ty + (ITEM_HEIGHT - font.lineHeight) / 2, textColor);
		}

		switch (activeTab) {
			case TAB_BACKGROUND -> renderBackgroundTab(g, mx, my);
			case TAB_PERFORMANCE -> renderPerformanceTab(g, mx, my);
			case TAB_UPDATER -> renderUpdaterTab(g, mx, my);
		}

		int ay = applyY();

		// Apply
		int applyBg = hoverApply ? 0xFF4A6ADA : 0xFF303048;
		g.fill(applyX(), ay, applyX() + applyW(), ay + ITEM_HEIGHT, applyBg);
		centerString(g, "Apply", applyX(), ay, applyW(), 0xFFEEEEFF);

		// Back
		int backBg = hoverBack ? 0xFF333340 : 0xFF222228;
		g.fill(backX(), ay, backX() + applyW(), ay + ITEM_HEIGHT, backBg);
		centerString(g, "Back", backX(), ay, applyW(), 0xFF888899);
	}

	private void renderBackgroundTab(GuiGraphics g, int mx, int my) {
		int cx = contentX() + PADDING;
		int cy = contentStartY();

		drawLabel(g, "Active Background", cx, cy);
		cy += font.lineHeight + 6;

		if (backgrounds.isEmpty()) {
			g.drawString(font, "No backgrounds found.", cx, cy, 0xFF555566);
			return;
		}

		// List
		for (int vi = 0; vi < BG_LIST_VISIBLE; vi++) {
			int dataIdx = vi + bgScrollOffset;
			if (dataIdx >= backgrounds.size()) break;

			String name = backgrounds.get(dataIdx);
			int iy = cy + vi * (ITEM_HEIGHT + 3);
			boolean sel = (dataIdx == selectedBgIndex);
			boolean hov = (vi == hoveredBgItem);

			int rowBg = sel ? 0xFF252535 : hov ? 0xFF1A1A24 : 0xFF161618;
			g.fill(cx, iy, cx + contentW() - PADDING * 2, iy + ITEM_HEIGHT, rowBg);

			if (sel) {
				// Left accent
				g.fill(cx, iy, cx + 2, iy + ITEM_HEIGHT, 0xFF7B9FFF);
			}

			// Tiny preview swatch
			ResourceLocation[] frames = Background.loadAnimatedFramePaths(name);
			if (frames != null && frames.length > 0) {
				ResourceLocation tex = BackgroundCache.getRegisterTexture(frames[0]);
				RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
				g.blit(tex, cx + 4, iy + 3, 0, 0, 28, ITEM_HEIGHT - 6, 28, ITEM_HEIGHT - 6);
			}

			int nameColor = sel ? 0xFFDDDDFF : hov ? 0xFFAAAAAA : 0xFF777788;
			g.drawString(font, formatName(name), cx + 38, iy + (ITEM_HEIGHT - font.lineHeight) / 2, nameColor);
		}

		// Scroll hint
		if (backgrounds.size() > BG_LIST_VISIBLE) {
			int total = backgrounds.size();
			drawSmallString(g, (bgScrollOffset + 1) + "–" +
							Math.min(bgScrollOffset + BG_LIST_VISIBLE, total) + " / " + total,
					cx, cy + BG_LIST_VISIBLE * (ITEM_HEIGHT + 3) + 2, 0xFF444455);
		}
	}

	private void renderPerformanceTab(GuiGraphics g, int mx, int my) {
		int cx = contentX() + PADDING;
		int cy = contentStartY();

		drawLabel(g, "Background FPS", cx, cy);
		cy += font.lineHeight + 8;

		// Value display
		String fpsStr = fpsValue + " fps";
		int fpsColor = fpsValue <= 10 ? 0xFF88FF99 : fpsValue <= 30 ? 0xFFFFDD88 : 0xFFFF9966;
		g.drawString(font, fpsStr, cx, cy, fpsColor);
		cy += font.lineHeight + 8;

		// Slider track
		int sw = sliderWidth();
		int sy = cy;
		g.fill(cx, sy + 4, cx + sw, sy + 8, 0xFF252530);

		// Fill
		int fillW = (int) ((fpsValue - 1) / 59f * sw);
		g.fill(cx, sy + 4, cx + fillW, sy + 8, 0xFF4A6ADA);

		// Thumb
		int thumbX = cx + fillW;
		boolean thumbHov = mx >= thumbX - 4 && mx <= thumbX + 4 && my >= sy && my <= sy + 16;
		int thumbColor = (draggingFps || thumbHov) ? 0xFFAEBEFF : 0xFF7B9FFF;
		g.fill(thumbX - 3, sy, thumbX + 3, sy + 16, thumbColor);

		cy += 24;

		int[] presets = {20, 30, 60};
		String[] labels = {"Low (20)", "Medium (30)", "High (60)"};
		int bw = 68, bx = cx;
		for (int i = 0; i < presets.length; i++) {
			boolean sel = (fpsValue == presets[i]);
			g.fill(bx, cy, bx + bw, cy + ITEM_HEIGHT, sel ? 0xFF303048 : 0xFF1A1A22);
			centerString(g, labels[i], bx, cy, bw, sel ? 0xFFDDDDFF : 0xFF666677);
			bx += bw + 4;
		}

		cy += ITEM_HEIGHT + 16;
		drawLabel(g, "Keyboard: [ − ]  [ + ] to adjust", cx, cy);
		drawSmallString(g, "Lower FPS reduces CPU/GPU load on the menu screen.", cx, cy + font.lineHeight + 4, 0xFF444455);
	}

	private void renderUpdaterTab(GuiGraphics g, int mx, int my) {
		int cx = contentX() + PADDING;
		int cy = contentStartY();

		drawLabel(g, Component.translatable("horizonui.config.autoupdater").getString(), cx, cy);
		cy += font.lineHeight + 8;

		// Toggle
		int tw = 44, th = 18;
		boolean hov = hoverUpdaterToggle;
		int toggleBg = autoUpdater ? (hov ? 0xFF4060CC : 0xFF3A56C0) : (hov ? 0xFF2A2A38 : 0xFF222230);
		g.fill(cx, cy, cx + tw, cy + th, toggleBg);

		// Thumb
		int thumbOff = autoUpdater ? (tw - 14) : 2;
		g.fill(cx + thumbOff, cy + 2, cx + thumbOff + 12, cy + th - 2,
				autoUpdater ? 0xFFAEBEFF : 0xFF555566);

		Component stateLabel = autoUpdater
				? Component.translatable("horizonui.config.autoupdater.on")
				: Component.translatable("horizonui.config.autoupdater.off");
		int stateColor = autoUpdater ? 0xFF88AAFF : 0xFF555566;
		g.drawString(font, stateLabel, cx + tw + 8, cy + (th - font.lineHeight) / 2, stateColor);

		cy += th + 16;
		drawSmallString(g, Component.translatable("horizonui.config.autoupdater.description").getString(), cx, cy, 0xFF444455);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int btn) {
		int imx = (int) mx, imy = (int) my;

		// Nav tabs
		for (int i = 0; i < TAB_LABELS.length; i++) {
			int ty = navTabY(i);
			if (imx >= 0 && imx < NAVBAR_WIDTH && imy >= ty && imy < ty + ITEM_HEIGHT) {
				activeTab = i;
				return true;
			}
		}

		// Apply
		int ay = applyY();
		if (imx >= applyX() && imx < applyX() + applyW() && imy >= ay && imy < ay + ITEM_HEIGHT) {
			applyAndClose();
			return true;
		}
		// Back
		if (imx >= backX() && imx < backX() + applyW() && imy >= ay && imy < ay + ITEM_HEIGHT) {
			MC.setScreen(parent);
			return true;
		}

		// Background list
		if (activeTab == TAB_BACKGROUND) {
			int cx = contentX() + PADDING;
			int cy = contentStartY() + font.lineHeight + 6;
			for (int vi = 0; vi < BG_LIST_VISIBLE; vi++) {
				int di = vi + bgScrollOffset;
				if (di >= backgrounds.size()) break;
				int iy = cy + vi * (ITEM_HEIGHT + 3);
				if (imx >= cx && imx < cx + contentW() - PADDING * 2 && imy >= iy && imy < iy + ITEM_HEIGHT) {
					selectedBgIndex = di;
					return true;
				}
			}
		}

		// Performance tab
		if (activeTab == TAB_PERFORMANCE) {
			// Slider
			int cx = contentX() + PADDING;
			int sw = sliderWidth();
			int sy = getPerformanceSliderY();

			if (imy >= sy && imy <= sy + 16 && imx >= cx && imx <= cx + sw) {
				draggingFps = true;
				fpsValue = sliderValueFromX(imx);
				return true;
			}

			// Presets
			int pcy = getPerformancePresetY();
			int[] presets = {20, 30, 60};
			int bw = 68, bx = cx;
			for (int preset : presets) {
				if (imx >= bx && imx < bx + bw && imy >= pcy && imy < pcy + ITEM_HEIGHT) {
					fpsValue = preset;
					return true;
				}
				bx += bw + 4;
			}
		}

		// Updater toggle
		if (activeTab == TAB_UPDATER) {
			int cx = contentX() + PADDING;
			int cy = contentStartY() + font.lineHeight + 8;
			if (imx >= cx && imx < cx + 44 && imy >= cy && imy < cy + 18) {
				autoUpdater = !autoUpdater;
				return true;
			}
		}

		return super.mouseClicked(mx, my, btn);
	}

	@Override
	public boolean mouseReleased(double mx, double my, int btn) {
		draggingFps = false;
		return super.mouseReleased(mx, my, btn);
	}

	@Override
	public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
		if (draggingFps && activeTab == TAB_PERFORMANCE) {
			fpsValue = sliderValueFromX((int) mx);
			return true;
		}
		return super.mouseDragged(mx, my, btn, dx, dy);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double hScroll, double vScroll) {
		if (activeTab == TAB_BACKGROUND && (int) mx > NAVBAR_WIDTH) {
			if (vScroll < 0)
				bgScrollOffset = Math.min(bgScrollOffset + 1, Math.max(0, backgrounds.size() - BG_LIST_VISIBLE));
			else bgScrollOffset = Math.max(bgScrollOffset - 1, 0);
			return true;
		}
		return super.mouseScrolled(mx, my, hScroll, vScroll);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == 256) {
			MC.setScreen(parent);
			return true;
		}

		if (activeTab == TAB_PERFORMANCE) {
			if (keyCode == 45 || keyCode == 333 || keyCode == 263) {
				fpsValue = Math.max(1, fpsValue - 1);
				return true;
			}
			if (keyCode == 61 || keyCode == 521 || keyCode == 334 || keyCode == 262) {
				fpsValue = Math.min(60, fpsValue + 1);
				return true;
			}
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public void mouseMoved(double mx, double my) {
		int imx = (int) mx, imy = (int) my;

		// Nav hover
		hoveredNavTab = -1;
		for (int i = 0; i < TAB_LABELS.length; i++) {
			int ty = navTabY(i);
			if (imx >= 0 && imx < NAVBAR_WIDTH && imy >= ty && imy < ty + ITEM_HEIGHT) {
				hoveredNavTab = i;
			}
		}

		// BG list hover
		hoveredBgItem = -1;
		if (activeTab == TAB_BACKGROUND) {
			int cx = contentX() + PADDING;
			int cy = contentStartY() + font.lineHeight + 6;
			for (int vi = 0; vi < BG_LIST_VISIBLE; vi++) {
				int iy = cy + vi * (ITEM_HEIGHT + 3);
				if (imx >= cx && imx < cx + contentW() - PADDING * 2 && imy >= iy && imy < iy + ITEM_HEIGHT) {
					hoveredBgItem = vi;
				}
			}
		}

		// Apply / Back hover
		int ay = applyY();
		hoverApply = imx >= applyX() && imx < applyX() + applyW() && imy >= ay && imy < ay + ITEM_HEIGHT;
		hoverBack = imx >= backX() && imx < backX() + applyW() && imy >= ay && imy < ay + ITEM_HEIGHT;

		// Updater toggle hover
		if (activeTab == TAB_UPDATER) {
			int cx = contentX() + PADDING;
			int cy = contentStartY() + font.lineHeight + 8;
			hoverUpdaterToggle = imx >= cx && imx < cx + 44 && imy >= cy && imy < cy + 18;
		} else {
			hoverUpdaterToggle = false;
		}
	}

	private void applyAndClose() {
		// Background
		if (!backgrounds.isEmpty()) {
			String chosen = backgrounds.get(selectedBgIndex);
			Config.getInstance().setBackground(chosen);
		}
		// FPS
		Config.getInstance().setBackgroundFrame(fpsValue);
		// Updater
		Config.getInstance().setAutoUpdater(autoUpdater);

		Config.getInstance().save();
		MC.setScreen(parent);
	}

	private void drawLabel(GuiGraphics g, String text, int x, int y) {
		g.drawString(font, text, x, y, 0xFF9999BB);
	}

	private void drawSmallString(GuiGraphics g, String text, int x, int y, int color) {
		g.pose().pushPose();
		g.pose().scale(0.75f, 0.75f, 1f);
		g.drawString(font, text, (int) (x / 0.75f), (int) (y / 0.75f), color);
		g.pose().popPose();
	}

	private void centerString(GuiGraphics g, String text, int x, int y, int w, int color) {
		int tw = font.width(text);
		g.drawString(font, text, x + (w - tw) / 2, y + (ITEM_HEIGHT - font.lineHeight) / 2, color);
	}

	private String formatName(String raw) {
		if (raw == null || raw.isEmpty()) return raw;
		String s = raw.replace("_", " ").replace("-", " ");
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	private int sliderValueFromX(int mx) {
		int cx = contentX() + PADDING;
		int sw = sliderWidth();
		float t = Math.max(0f, Math.min(1f, (mx - cx) / (float) sw));
		return Math.round(1 + t * 59);
	}

	@Override
	public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
	}
}