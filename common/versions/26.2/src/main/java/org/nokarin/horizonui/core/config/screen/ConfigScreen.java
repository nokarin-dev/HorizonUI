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

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import org.nokarin.horizonui.utils.McCompat;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.BackgroundBuilder;
import org.nokarin.horizonui.core.background.BackgroundRenderer;
import org.nokarin.horizonui.core.background.cache.BackgroundCache;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.config.ConfigData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ConfigScreen extends Screen {
  private static final int SIDEBAR_W = 136;
  private static final int HEADER_H = 36;
  private static final int FOOTER_H = 40;
  private static final int BG_ROWS = 10;
  private static final int THUMB_W = 48;
  private static final int THUMB_H = 28;
  private static final File EXPORT_FILE = new File(Constants.configDir, "horizonui/horizonui-export.json");

  private static final String[] TABS = {"Background", "Performance", "Discord", "General", "Customize"};

  private final Screen parent;
  private final ConfigHits hits = new ConfigHits();

  private int tab;
  private int scroll;
  private int maxScroll;

  private List<String> backgrounds = new ArrayList<>();
  private final Map<String, Identifier> thumbSrc = new HashMap<>();
  private final Map<String, Identifier> thumbTex = new HashMap<>();
  private final Map<String, String> creators = new HashMap<>();
  private int selectedBg;
  private int bgScroll;

  private int fps;
  private boolean dragFps;

  private boolean rpcOn;
  private int rpcSec;
  private boolean dragRpc;
  private boolean dragAfk;
  private boolean showHealth, showArmor, showLevel, showTime, showBiome, showDimension;
  private boolean showParty, showHead, dynamicImages, useTemplates;
  private boolean showCoords, showServerIp, showServerName, showPlayerCount, showWorldName;
  private boolean obfuscateHardcore, hideWhileAfk, detectAfk, autoDetect;
  private int timeFmt;
  private int afkMin;
  private int coordPrec;
  private String activeTpl;
  private boolean dragReconnectN;
  private boolean dragReconnectD;

  private boolean autoUpdater;
  private boolean trackStats;
  private boolean autoReconnect, debugMode, verboseMode, useButtons;
  private int reconnectN;
  private int reconnectSec;

  private EditBox fldMenu, fldLoad, fldPause, fldTplDet, fldTplState, fldJoin, fldSpect;
  private String status = "";
  private long statusUntil;

  private int hoverTab = -1;
  private int hoverBg = -1;
  private int hoverFpsChip = -1;
  private int hoverTimeChip = -1;
  private int hoverCoordChip = -1;
  private int hoverTplChip = -1;

  public ConfigScreen(Screen parent) {
    super(Component.translatable("horizonui.config.title"));
    this.parent = parent;
  }

  // Lifecycle

  @Override
  protected void init() {
    super.init();
    readConfig();
    rebuildFields();
  }

  @Override
  public void removed() {
    thumbTex.clear();
    creators.clear();
    BackgroundCache.clear();
    super.removed();
  }

  // Layout

  private int sideX() { return 0; }
  private int sideW() { return SIDEBAR_W; }
  private int bodyX() { return SIDEBAR_W + ConfigUi.PAD; }
  private int bodyW() { return width - SIDEBAR_W - ConfigUi.PAD * 2; }
  private int bodyTop() { return HEADER_H + ConfigUi.PAD; }
  private int bodyBottom() { return height - FOOTER_H - ConfigUi.PAD; }
  private int bodyH() { return bodyBottom() - bodyTop(); }
  private int footerY() { return height - FOOTER_H + (FOOTER_H - ConfigUi.BTN_H) / 2; }

  // Render

  @Override
  public void extractRenderState(@NotNull GuiGraphicsExtractor g, int mx, int my, float pt) {
    drawWallpaper(g, pt);
    hits.clear();
    prefetchThumbs();

    McCompat.enableBlend();
    McCompat.defaultBlendFunc();

    drawChrome(g, mx, my);
    ConfigUi.rect(g, bodyX(), bodyTop(), bodyW(), bodyH(), ConfigUi.BG);
    g.enableScissor(bodyX(), bodyTop(), bodyX() + bodyW(), bodyBottom());
    switch (tab) {
      case 0 -> drawBackgroundTab(g, mx, my);
      case 1 -> drawPerformanceTab(g, mx, my);
      case 2 -> drawDiscordTab(g, mx, my);
      case 3 -> drawGeneralTab(g, mx, my);
      case 4 -> drawCustomizeTab(g, mx, my);
    }
    g.disableScissor();
    drawFooter(g, mx, my);
    syncFields();
    super.extractRenderState(g, mx, my, pt);
    McCompat.disableBlend();
  }

  @Override
  public void extractBackground(@NotNull GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {}

  private void drawWallpaper(GuiGraphicsExtractor g, float pt) {
    BackgroundBuilder.renderFrozenBackground(g, width, height);
    McCompat.enableBlend();
    McCompat.defaultBlendFunc();
    ConfigUi.rect(g, 0, 0, width, height, ConfigUi.OVERLAY);
  }

  private void drawChrome(GuiGraphicsExtractor g, int mx, int my) {
    ConfigUi.rect(g, 0, 0, SIDEBAR_W, height, ConfigUi.BG);
    ConfigUi.rect(g, 0, 0, width, HEADER_H, ConfigUi.BG_DARK);
    ConfigUi.rect(g, 0, height - FOOTER_H, width, FOOTER_H, ConfigUi.BG_DARK);

    ConfigUi.text(font, g, Constants.MOD_NAME, ConfigUi.PAD, (HEADER_H - font.lineHeight) / 2);
    String ver = Constants.VERSION_ID + "-" + Constants.VERSION_TYPE;
    ConfigUi.hint(font, g, ver, width - font.width(ver) - ConfigUi.PAD, (HEADER_H - font.lineHeight) / 2);

    for (int i = 0; i < TABS.length; i++) {
      int ty = HEADER_H + ConfigUi.PAD + i * (ConfigUi.ROW_H + 4);
      boolean active = i == tab;
      boolean hov = i == hoverTab;
      ConfigUi.tab(font, g, 8, ty, SIDEBAR_W - 16, ConfigUi.ROW_H, TABS[i], active, hov);
      if (ConfigUi.in(mx, my, 0, ty, SIDEBAR_W, ConfigUi.ROW_H)) {
        int t = i;
        hits.add(0, ty, SIDEBAR_W, ConfigUi.ROW_H, () -> switchTab(t));
      }
    }
  }

  private void drawFooter(GuiGraphicsExtractor g, int mx, int my) {
    int fy = footerY();
    int bw = 80;
    int gap = ConfigUi.GAP;
    int sx = width - ConfigUi.PAD - bw * 2 - gap;
    boolean hovBack = ConfigUi.in(mx, my, sx, fy, bw, ConfigUi.BTN_H);
    boolean hovApply = ConfigUi.in(mx, my, sx + bw + gap, fy, bw, ConfigUi.BTN_H);
    ConfigUi.button(font, g, sx, fy, bw, ConfigUi.BTN_H,
        Component.translatable("horizonui.config.back").getString(), false, hovBack);
    ConfigUi.button(font, g, sx + bw + gap, fy, bw, ConfigUi.BTN_H,
        Component.translatable("horizonui.config.background.apply").getString(), true, hovApply);
    hits.add(sx, fy, bw, ConfigUi.BTN_H, () -> Minecraft.getInstance().setScreenAndShow(parent));
    hits.add(sx + bw + gap, fy, bw, ConfigUi.BTN_H, this::applyAndClose);
  }

  // Tabs

  private void drawBackgroundTab(GuiGraphicsExtractor g, int mx, int my) {
    int x = bodyX();
    int y = bodyTop() - scroll;
    int w = bodyW();
    ConfigUi.rect(g, x, y, w, bodyH(), ConfigUi.BG);
    ConfigUi.title(font, g, "Backgrounds", x + ConfigUi.PAD, y + ConfigUi.PAD);

    int listY = y + 26;
    int rowStep = ConfigUi.ROW_H + 4;
    if (backgrounds.isEmpty()) {
      ConfigUi.hint(font, g, "No backgrounds found.", x + ConfigUi.PAD, listY);
      maxScroll = 0;
      return;
    }

    for (int i = 0; i < BG_ROWS; i++) {
      int idx = i + bgScroll;
      if (idx >= backgrounds.size()) break;
      String name = backgrounds.get(idx);
      int ry = listY + i * rowStep;
      boolean sel = idx == selectedBg;
      boolean hov = i == hoverBg;
      int rowBg = sel ? ConfigUi.BG_ROW_SEL : hov ? ConfigUi.BG_ROW_HOVER : ConfigUi.BG_ROW;
      ConfigUi.rect(g, x + ConfigUi.PAD, ry, w - ConfigUi.PAD * 2, ConfigUi.ROW_H, rowBg);

      int tx = x + ConfigUi.PAD + 6;
      int ty = ry + (ConfigUi.ROW_H - THUMB_H) / 2;
      Identifier tex = resolveThumb(name);
      ConfigThumb.draw(g, tex, tx, ty, THUMB_W, THUMB_H);

      int nx = tx + THUMB_W + ConfigUi.GAP;
      ConfigUi.text(font, g, fmt(name), nx, ry + 5);
      if (!name.equals("default")) {
        ConfigUi.hint(font, g, "by " + creator(name), nx, ry + 16);
      }
      if (BackgroundRenderer.isGifBackground(name)) {
        ConfigUi.hint(font, g, "GIF", nx + font.width(fmt(name)) + 6, ry + 5);
      }

      int hx = x + ConfigUi.PAD;
      if (ConfigUi.in(mx, my, hx, ry, w - ConfigUi.PAD * 2, ConfigUi.ROW_H)) {
        int pick = idx;
        hits.addClipped(hx, ry, w - ConfigUi.PAD * 2, ConfigUi.ROW_H, bodyTop(), bodyBottom(), () -> selectedBg = pick);
      }
    }

    if (backgrounds.size() > BG_ROWS) {
      ConfigUi.hint(font, g,
          (bgScroll + 1) + "–" + Math.min(bgScroll + BG_ROWS, backgrounds.size()) + " / " + backgrounds.size(),
          x + ConfigUi.PAD, listY + BG_ROWS * rowStep);
    }
    maxScroll = 0;
  }

  private void drawPerformanceTab(GuiGraphicsExtractor g, int mx, int my) {
    int x = bodyX();
    int y = bodyTop() - scroll;
    int w = bodyW();
    int panelH = 140;
    ConfigUi.rect(g, x, y, w, panelH, ConfigUi.BG);
    ConfigUi.title(font, g, "Background Animation", x + ConfigUi.PAD, y + ConfigUi.PAD);

    int sy = y + 30;
    float t = ConfigUi.clamp01((fps - 1) / 59f);
    ConfigUi.slider(font, g, x + ConfigUi.PAD, sy, w - ConfigUi.PAD * 2, "Frame rate", fps + " fps", t, dragFps);

    int cy = sy + 34;
    int[] presets = {20, 30, 60};
    String[] labels = {"Low 20", "Med 30", "High 60"};
    int chipW = 72;
    int bx = x + ConfigUi.PAD;
    for (int i = 0; i < presets.length; i++) {
      boolean sel = fps == presets[i];
      boolean hov = i == hoverFpsChip;
      ConfigUi.chip(font, g, bx, cy, chipW, ConfigUi.BTN_H, labels[i], sel, hov);
      int p = presets[i];
      hits.addClipped(bx, cy, chipW, ConfigUi.BTN_H, bodyTop(), bodyBottom(), () -> fps = p);
      bx += chipW + 6;
    }
    ConfigUi.hint(font, g, "Lower FPS = less CPU/GPU on menus.", x + ConfigUi.PAD, cy + ConfigUi.BTN_H + 6);
    maxScroll = Math.max(0, panelH + 20 - bodyH());
  }

  private void drawDiscordTab(GuiGraphicsExtractor g, int mx, int my) {
    int x = bodyX();
    int y = bodyTop() - scroll;
    int w = bodyW();
    int start = y;
    int gap = ConfigUi.GAP;

    y = drawSection(g, mx, my, x, y, w, 96, "Discord RPC", ly -> {
      ly = toggle(g, mx, my, x + ConfigUi.PAD, ly, w - ConfigUi.PAD * 2, "Enable Discord RPC", () -> rpcOn, v -> rpcOn = v);
      float t = ConfigUi.clamp01((rpcSec - 1) / 59f);
      ConfigUi.slider(font, g, x + ConfigUi.PAD, ly, w - ConfigUi.PAD * 2, "Update interval", rpcSec + "s", t, dragRpc);
      return ly + 30;
    }) + gap;

    int colW = (w - ConfigUi.PAD * 3) / 2;
    int rx = x + ConfigUi.PAD * 2 + colW;
    y = drawSection(g, mx, my, x, y, w, 30 + 5 * ConfigUi.ROW_H, "Show in status", ly -> {
      int l = ly, r = ly;
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Health", () -> showHealth, v -> showHealth = v);
      r = toggle(g, mx, my, rx, r, colW, "Armor", () -> showArmor, v -> showArmor = v);
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Level", () -> showLevel, v -> showLevel = v);
      r = toggle(g, mx, my, rx, r, colW, "Party", () -> showParty, v -> showParty = v);
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Play time", () -> showTime, v -> showTime = v);
      r = toggle(g, mx, my, rx, r, colW, "Player head", () -> showHead, v -> showHead = v);
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Biome", () -> showBiome, v -> showBiome = v);
      r = toggle(g, mx, my, rx, r, colW, "Dynamic images", () -> dynamicImages, v -> dynamicImages = v);
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Dimension", () -> showDimension, v -> showDimension = v);
      toggle(g, mx, my, rx, r, colW, "Use templates", () -> useTemplates, v -> useTemplates = v);
      return ly + 5 * ConfigUi.ROW_H;
    }) + gap;

    y = drawSection(g, mx, my, x, y, w, 62, "Time format", ly -> {
      String[] labels = {"Elapsed", "Remaining", "Hidden"};
      int chipW = 84;
      int bx = x + ConfigUi.PAD;
      for (int i = 0; i < labels.length; i++) {
        boolean sel = timeFmt == i;
        boolean hov = i == hoverTimeChip;
        ConfigUi.chip(font, g, bx, ly, chipW, ConfigUi.BTN_H, labels[i], sel, hov);
        int fi = i;
        hits.addClipped(bx, ly, chipW, ConfigUi.BTN_H, bodyTop(), bodyBottom(), () -> timeFmt = fi);
        bx += chipW + 6;
      }
      return ly + ConfigUi.BTN_H;
    }) + gap;

    y = drawSection(g, mx, my, x, y, w, 30 + 5 * ConfigUi.ROW_H + 80, "Privacy", ly -> {
      int l = ly, r = ly;
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Coordinates", () -> showCoords, v -> showCoords = v);
      r = toggle(g, mx, my, rx, r, colW, "Server IP", () -> showServerIp, v -> showServerIp = v);
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Server name", () -> showServerName, v -> showServerName = v);
      r = toggle(g, mx, my, rx, r, colW, "Player count", () -> showPlayerCount, v -> showPlayerCount = v);
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "World name", () -> showWorldName, v -> showWorldName = v);
      r = toggle(g, mx, my, rx, r, colW, "Obfuscate hardcore", () -> obfuscateHardcore, v -> obfuscateHardcore = v);
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Hide while AFK", () -> hideWhileAfk, v -> hideWhileAfk = v);
      r = toggle(g, mx, my, rx, r, colW, "Detect AFK", () -> detectAfk, v -> detectAfk = v);
      int sy = Math.max(l, r);
      toggle(g, mx, my, x + ConfigUi.PAD, sy, colW, "Auto-detect activity", () -> autoDetect, v -> autoDetect = v);
      int sliderY = sy + ConfigUi.ROW_H + 4;
      float t = ConfigUi.clamp01((afkMin - 1) / 29f);
      ConfigUi.slider(font, g, x + ConfigUi.PAD, sliderY, w - ConfigUi.PAD * 2, "AFK timeout", afkMin + " min", t, dragAfk);
      ConfigUi.hint(font, g, "Coordinate precision", x + ConfigUi.PAD, sliderY + 30);
      int precY = sliderY + 42;
      int bx = x + ConfigUi.PAD;
      for (int i = 0; i <= 4; i++) {
        boolean sel = coordPrec == i;
        boolean hov = i == hoverCoordChip;
        ConfigUi.chip(font, g, bx, precY, 32, ConfigUi.BTN_H, String.valueOf(i), sel, hov);
        int pi = i;
        hits.addClipped(bx, precY, 32, ConfigUi.BTN_H, bodyTop(), bodyBottom(), () -> coordPrec = pi);
        bx += 36;
      }
      return precY + ConfigUi.BTN_H;
    }) + gap;

    y = drawSection(g, mx, my, x, y, w, 62, "Style preset", ly -> {
      String[] tpls = {"casual", "detailed", "streaming"};
      String[] labels = {"Casual", "Detailed", "Streaming"};
      int chipW = (w - ConfigUi.PAD * 2 - 12) / 3;
      int bx = x + ConfigUi.PAD;
      for (int i = 0; i < tpls.length; i++) {
        boolean sel = tpls[i].equals(activeTpl);
        boolean hov = i == hoverTplChip;
        ConfigUi.chip(font, g, bx, ly, chipW, ConfigUi.BTN_H, labels[i], sel, hov);
        String tpl = tpls[i];
        hits.addClipped(bx, ly, chipW, ConfigUi.BTN_H, bodyTop(), bodyBottom(), () -> activeTpl = tpl);
        bx += chipW + 6;
      }
      return ly + ConfigUi.BTN_H;
    });

    maxScroll = Math.max(0, y - start - bodyH());
  }

  private void drawGeneralTab(GuiGraphicsExtractor g, int mx, int my) {
    int x = bodyX();
    int y = bodyTop() - scroll;
    int w = bodyW();
    int start = y;
    int gap = ConfigUi.GAP;

    y = drawSection(g, mx, my, x, y, w, 110, "Updates", ly -> {
      ly = toggle(g, mx, my, x + ConfigUi.PAD, ly, w - ConfigUi.PAD * 2,
          Component.translatable("horizonui.config.autoupdater").getString(), () -> autoUpdater, v -> autoUpdater = v);
      ConfigUi.hint(font, g,
          Component.translatable("horizonui.config.autoupdater.description").getString(),
          x + ConfigUi.PAD, ly + 2);
      return ly + 16;
    }) + gap;

    y = drawSection(g, mx, my, x, y, w, 68, "Statistics", ly ->
        toggle(g, mx, my, x + ConfigUi.PAD, ly, w - ConfigUi.PAD * 2,
            "Track play statistics for Discord", () -> trackStats, v -> trackStats = v)
    ) + gap;

    int colW = (w - ConfigUi.PAD * 3) / 2;
    int rx = x + ConfigUi.PAD * 2 + colW;
    y = drawSection(g, mx, my, x, y, w, 30 + 3 * ConfigUi.ROW_H + 72, "Discord — Advanced", ly -> {
      int l = ly, r = ly;
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Auto reconnect", () -> autoReconnect, v -> autoReconnect = v);
      r = toggle(g, mx, my, rx, r, colW, "Debug mode", () -> debugMode, v -> debugMode = v);
      l = toggle(g, mx, my, x + ConfigUi.PAD, l, colW, "Verbose logging", () -> verboseMode, v -> verboseMode = v);
      toggle(g, mx, my, rx, r, colW, "Show join buttons", () -> useButtons, v -> useButtons = v);
      int sy = Math.max(l, r) + 4;
      float t1 = ConfigUi.clamp01((reconnectN - 1) / 9f);
      ConfigUi.slider(font, g, x + ConfigUi.PAD, sy, w - ConfigUi.PAD * 2, "Reconnect attempts",
          String.valueOf(reconnectN), t1, dragReconnectN);
      float t2 = ConfigUi.clamp01((reconnectSec - 1) / 29f);
      ConfigUi.slider(font, g, x + ConfigUi.PAD, sy + 34, w - ConfigUi.PAD * 2, "Reconnect delay",
          reconnectSec + "s", t2, dragReconnectD);
      return sy + 64;
    });

    maxScroll = Math.max(0, y - start - bodyH());
  }

  private void drawCustomizeTab(GuiGraphicsExtractor g, int mx, int my) {
    int x = bodyX();
    int y = bodyTop() - scroll;
    int w = bodyW();
    int start = y;
    int gap = ConfigUi.GAP;
    int fw = w - ConfigUi.PAD * 2;
    int fx = x + ConfigUi.PAD;

    y = drawSection(g, mx, my, x, y, w, 148, "Custom messages", ly -> {
      fieldLabel(g, "Menu", fx, ly);
      ConfigUi.inputBg(g, fx, ly + 10, fw, 20, fldMenu != null && fldMenu.isFocused());
      fieldLabel(g, "Loading", fx, ly + 38);
      ConfigUi.inputBg(g, fx, ly + 48, fw, 20, fldLoad != null && fldLoad.isFocused());
      fieldLabel(g, "Paused", fx, ly + 76);
      ConfigUi.inputBg(g, fx, ly + 86, fw, 20, fldPause != null && fldPause.isFocused());
      return ly + 110;
    }) + gap;

    y = drawSection(g, mx, my, x, y, w, 108, "Template — " + fmt(activeTpl), ly -> {
      ConfigUi.hint(font, g, "Uses style preset from Discord tab.", fx, ly);
      fieldLabel(g, "Details", fx, ly + 14);
      ConfigUi.inputBg(g, fx, ly + 24, fw, 20, fldTplDet != null && fldTplDet.isFocused());
      fieldLabel(g, "State", fx, ly + 52);
      ConfigUi.inputBg(g, fx, ly + 62, fw, 20, fldTplState != null && fldTplState.isFocused());
      return ly + 88;
    }) + gap;

    y = drawSection(g, mx, my, x, y, w, 88, "Discord buttons", ly -> {
      fieldLabel(g, "Join button", fx, ly);
      ConfigUi.inputBg(g, fx, ly + 10, fw, 20, fldJoin != null && fldJoin.isFocused());
      fieldLabel(g, "Spectate button", fx, ly + 38);
      ConfigUi.inputBg(g, fx, ly + 48, fw, 20, fldSpect != null && fldSpect.isFocused());
      return ly + 72;
    }) + gap;

    drawSection(g, mx, my, x, y, w, 64, "Backup", ly -> {
      int bw = (fw - ConfigUi.GAP) / 2;
      boolean hovE = ConfigUi.in(mx, my, fx, ly, bw, ConfigUi.BTN_H);
      boolean hovI = ConfigUi.in(mx, my, fx + bw + ConfigUi.GAP, ly, bw, ConfigUi.BTN_H);
      ConfigUi.button(font, g, fx, ly, bw, ConfigUi.BTN_H, "Export config", false, hovE);
      ConfigUi.button(font, g, fx + bw + ConfigUi.GAP, ly, bw, ConfigUi.BTN_H, "Import config", false, hovI);
      hits.addClipped(fx, ly, bw, ConfigUi.BTN_H, bodyTop(), bodyBottom(), this::exportConfig);
      hits.addClipped(fx + bw + ConfigUi.GAP, ly, bw, ConfigUi.BTN_H, bodyTop(), bodyBottom(), this::importConfig);
      if (System.currentTimeMillis() < statusUntil && !status.isEmpty()) {
        ConfigUi.hint(font, g, status, fx, ly + ConfigUi.BTN_H + 4);
      }
      return ly + ConfigUi.BTN_H;
    });

    maxScroll = Math.max(0, y - start + 64 - bodyH());
  }

  private interface SectionBody {
    int run(int contentY);
  }

  private int drawSection(GuiGraphicsExtractor g, int mx, int my, int x, int y, int w, int h,
                          String title, SectionBody body) {
    ConfigUi.rect(g, x, y, w, h, ConfigUi.BG);
    ConfigUi.title(font, g, title, x + ConfigUi.PAD, y + ConfigUi.PAD);
    body.run(y + 24);
    return y + h;
  }

  private int toggle(GuiGraphicsExtractor g, int mx, int my, int x, int y, int w,
                     String label, BooleanSupplier get, Consumer<Boolean> set) {
    boolean on = get.getAsBoolean();
    boolean hov = ConfigUi.in(mx, my, x, y, w, ConfigUi.ROW_H);
    ConfigUi.toggle(font, g, x, y, w, label, on, hov);
    if (hov) hits.addClipped(x, y, w, ConfigUi.ROW_H, bodyTop(), bodyBottom(), () -> set.accept(!get.getAsBoolean()));
    return y + ConfigUi.ROW_H;
  }

  private void fieldLabel(GuiGraphicsExtractor g, String text, int x, int y) {
    ConfigUi.label(font, g, text, x, y);
  }

  // Input

  @Override
  public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
    double mx = event.x();
    double my = event.y();
    int btn = event.button();

    if (my >= height - FOOTER_H && handleFooter((int) mx, (int) my)) return true;
    if (hits.click((int) mx, (int) my)) return true;
    if (trySliderClick(mx, my)) return true;
    if (my < height - FOOTER_H && super.mouseClicked(event, doubled)) return true;
    return false;
  }

  private boolean handleFooter(int mx, int my) {
    int fy = footerY();
    int bw = 80;
    int gap = ConfigUi.GAP;
    int sx = width - ConfigUi.PAD - bw * 2 - gap;
    if (ConfigUi.in(mx, my, sx, fy, bw, ConfigUi.BTN_H)) {
      Minecraft.getInstance().setScreenAndShow(parent);
      return true;
    }
    if (ConfigUi.in(mx, my, sx + bw + gap, fy, bw, ConfigUi.BTN_H)) {
      applyAndClose();
      return true;
    }
    return false;
  }

  private boolean trySliderClick(double mx, double my) {
    int x = bodyX() + ConfigUi.PAD;
    int sw = bodyW() - ConfigUi.PAD * 2;
    int imx = (int) mx, imy = (int) my;
    if (tab == 1) {
      int sy = bodyTop() - scroll + 30;
      if (ConfigUi.in(imx, imy, x, sy, sw, 30)) {
        dragFps = true;
        fps = sliderVal(imx, x, sw, 1, 60);
        return true;
      }
    }
    if (tab == 2) {
      int base = bodyTop() - scroll;
      int rpcY = base + 24 + ConfigUi.ROW_H;
      if (ConfigUi.in(imx, imy, x, rpcY, sw, 30)) {
        dragRpc = true;
        rpcSec = sliderVal(imx, x, sw, 1, 60);
        return true;
      }
      int privacyTop = base + 96 + ConfigUi.GAP + (30 + 5 * ConfigUi.ROW_H) + ConfigUi.GAP + 62 + ConfigUi.GAP;
      int afkY = privacyTop + 24 + 5 * ConfigUi.ROW_H + ConfigUi.ROW_H + 4;
      if (ConfigUi.in(imx, imy, x, afkY, sw, 30)) {
        dragAfk = true;
        afkMin = sliderVal(imx, x, sw, 1, 30);
        return true;
      }
    }
    if (tab == 3) {
      int base = bodyTop() - scroll;
      int advTop = base + 110 + ConfigUi.GAP + 68 + ConfigUi.GAP;
      int sy = advTop + 24 + 3 * ConfigUi.ROW_H + 4;
      if (ConfigUi.in(imx, imy, x, sy, sw, 30)) {
        dragReconnectN = true;
        reconnectN = sliderVal(imx, x, sw, 1, 10);
        return true;
      }
      if (ConfigUi.in(imx, imy, x, sy + 34, sw, 30)) {
        dragReconnectD = true;
        reconnectSec = sliderVal(imx, x, sw, 1, 30);
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean mouseReleased(MouseButtonEvent event) {
    double mx = event.x();
    double my = event.y();
    int btn = event.button();

    dragFps = dragRpc = dragAfk = dragReconnectN = dragReconnectD = false;
    return super.mouseReleased(event);
  }

  @Override
  public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
    double mx = event.x();
    double my = event.y();
    int btn = event.button();

    int x = bodyX() + ConfigUi.PAD;
    int sw = bodyW() - ConfigUi.PAD * 2;
    if (dragFps) { fps = sliderVal((int) mx, x, sw, 1, 60); return true; }
    if (dragRpc) { rpcSec = sliderVal((int) mx, x, sw, 1, 60); return true; }
    if (dragAfk) { afkMin = sliderVal((int) mx, x, sw, 1, 30); return true; }
    if (dragReconnectN) { reconnectN = sliderVal((int) mx, x, sw, 1, 10); return true; }
    if (dragReconnectD) { reconnectSec = sliderVal((int) mx, x, sw, 1, 30); return true; }
    return super.mouseDragged(event, dx, dy);
  }

  @Override
  public boolean mouseScrolled(double mx, double my, double hScroll, double vScroll) {
    if (tab == 0 && mx > SIDEBAR_W) {
      if (vScroll < 0) bgScroll = Math.min(bgScroll + 1, Math.max(0, backgrounds.size() - BG_ROWS));
      else bgScroll = Math.max(bgScroll - 1, 0);
      return true;
    }
    if (maxScroll > 0 && mx > SIDEBAR_W) {
      scroll = (int) Math.max(0, Math.min(maxScroll, scroll - vScroll * 16));
      return true;
    }
    return super.mouseScrolled(mx, my, hScroll, vScroll);
  }

  @Override
  public boolean keyPressed(KeyEvent event) {
    int keyCode = event.key();
    int scanCode = event.scancode();
    int modifiers = event.modifiers();

    if (keyCode == 256) {
      Minecraft.getInstance().setScreenAndShow(parent);
      return true;
    }
    if (tab == 1 && (keyCode == 45 || keyCode == 333 || keyCode == 263)) {
      fps = Math.max(1, fps - 1);
      return true;
    }
    if (tab == 1 && (keyCode == 61 || keyCode == 521 || keyCode == 334 || keyCode == 262)) {
      fps = Math.min(60, fps + 1);
      return true;
    }
    return super.keyPressed(event);
  }

  @Override
  public void mouseMoved(double mx, double my) {
    int ix = (int) mx, iy = (int) my;
    hoverTab = hoverBg = hoverFpsChip = hoverTimeChip = hoverCoordChip = hoverTplChip = -1;
    for (int i = 0; i < TABS.length; i++) {
      int ty = HEADER_H + ConfigUi.PAD + i * (ConfigUi.ROW_H + 4);
      if (ConfigUi.in(ix, iy, 0, ty, SIDEBAR_W, ConfigUi.ROW_H)) hoverTab = i;
    }
    if (tab == 0) {
      int ly = bodyTop() - scroll + 26;
      for (int i = 0; i < BG_ROWS; i++) {
        int ry = ly + i * (ConfigUi.ROW_H + 4);
        if (ConfigUi.in(ix, iy, bodyX() + ConfigUi.PAD, ry, bodyW() - ConfigUi.PAD * 2, ConfigUi.ROW_H)) hoverBg = i;
      }
    }
  }

  // Config I/O

  private void readConfig() {
    backgrounds = new ArrayList<>();
    backgrounds.add("default");
    for (String n : BackgroundRenderer.getAvailableBackgrounds()) {
      if (!n.equalsIgnoreCase("default")) backgrounds.add(n);
    }
    thumbSrc.clear();
    for (String n : backgrounds) {
      Identifier loc = BackgroundRenderer.getThumbnailLoc(n);
      if (loc != null) thumbSrc.put(n, loc);
    }
    Config cfg = Config.getInstance();
    selectedBg = Math.max(0, backgrounds.indexOf(cfg.getBackground()));
    clampBgScroll();
    fps = cfg.getBackgroundFrame();
    autoUpdater = cfg.getAutoUpdater();
    ConfigData.DiscordRpcConfig rpc = cfg.getDiscordRpcConfig();
    rpcOn = rpc.enabled;
    rpcSec = Math.max(1, rpc.updateInterval / 1000);
    trackStats = rpc.trackStatistics;
    ConfigData.DisplayOptions d = rpc.display;
    showHealth = d.showHealth;
    showArmor = d.showArmor;
    showLevel = d.showLevel;
    showTime = d.showTime;
    showBiome = d.showBiome;
    showDimension = d.showDimension;
    showParty = d.showParty;
    showHead = d.showHead;
    dynamicImages = d.dynamicImages;
    useTemplates = d.useTemplates;
    activeTpl = d.activeTemplate;
    timeFmt = d.timeFormat.ordinal();
    ConfigData.PrivacySettings p = rpc.privacy;
    showCoords = p.showCoordinates;
    showServerIp = p.showServerIp;
    showServerName = p.showServerName;
    showPlayerCount = p.showPlayerCount;
    showWorldName = p.showWorldName;
    obfuscateHardcore = p.obfuscateInHardcore;
    hideWhileAfk = p.hideWhileAfk;
    detectAfk = p.detectAfk;
    autoDetect = p.autoDetectActivity;
    afkMin = Math.max(1, p.afkTimeout / 60_000);
    coordPrec = Math.max(0, Math.min(4, p.coordinatePrecision));
    ConfigData.AdvancedOptions adv = rpc.advanced;
    autoReconnect = adv.autoReconnect;
    debugMode = adv.debugMode;
    verboseMode = adv.verboseMode;
    useButtons = adv.useButtons;
    reconnectN = Math.max(1, Math.min(10, adv.maxReconnectAttempts));
    reconnectSec = Math.max(1, adv.reconnectDelay / 1000);
  }

  private void applyAndClose() {
    Config cfg = Config.getInstance();
    if (!backgrounds.isEmpty()) cfg.setBackground(backgrounds.get(selectedBg));
    cfg.setBackgroundFrame(fps);
    cfg.setAutoUpdater(autoUpdater);
    cfg.setDiscordRpcEnabled(rpcOn);
    cfg.setDiscordUpdateInterval(rpcSec * 1000);
    ConfigData.DiscordRpcConfig rpc = cfg.getDiscordRpcConfig();
    rpc.trackStatistics = trackStats;
    ConfigData.DisplayOptions d = rpc.display;
    d.showHealth = showHealth;
    d.showArmor = showArmor;
    d.showLevel = showLevel;
    d.showTime = showTime;
    d.showBiome = showBiome;
    d.showDimension = showDimension;
    d.showParty = showParty;
    d.showHead = showHead;
    d.dynamicImages = dynamicImages;
    d.useTemplates = useTemplates;
    d.activeTemplate = activeTpl;
    d.timeFormat = ConfigData.DisplayOptions.TimeFormat.values()[timeFmt];
    ConfigData.PrivacySettings p = rpc.privacy;
    p.showCoordinates = showCoords;
    p.showServerIp = showServerIp;
    p.showServerName = showServerName;
    p.showPlayerCount = showPlayerCount;
    p.showWorldName = showWorldName;
    p.obfuscateInHardcore = obfuscateHardcore;
    p.hideWhileAfk = hideWhileAfk;
    p.detectAfk = detectAfk;
    p.autoDetectActivity = autoDetect;
    p.afkTimeout = afkMin * 60_000;
    p.coordinatePrecision = coordPrec;
    ConfigData.AdvancedOptions adv = rpc.advanced;
    adv.autoReconnect = autoReconnect;
    adv.debugMode = debugMode;
    adv.verboseMode = verboseMode;
    adv.useButtons = useButtons;
    adv.maxReconnectAttempts = reconnectN;
    adv.reconnectDelay = reconnectSec * 1000;
    if (fldMenu != null) {
      rpc.customMessages.put("menu", fldMenu.getValue());
      rpc.customMessages.put("loading", fldLoad.getValue());
      rpc.customMessages.put("paused", fldPause.getValue());
      ConfigData.PresenceTemplate tpl = rpc.templates.computeIfAbsent(activeTpl, ConfigData.PresenceTemplate::new);
      tpl.details = fldTplDet.getValue();
      tpl.state = fldTplState.getValue();
      adv.joinButtonText = fldJoin.getValue();
      adv.spectateButtonText = fldSpect.getValue();
    }
    cfg.save();
    BackgroundBuilder.selectBackground(cfg.getBackground());
    Minecraft.getInstance().setScreenAndShow(parent);
  }

  // Helpers

  private void switchTab(int t) {
    tab = t;
    scroll = 0;
    rebuildFields();
  }

  private void rebuildFields() {
    removeField(fldMenu);
    removeField(fldLoad);
    removeField(fldPause);
    removeField(fldTplDet);
    removeField(fldTplState);
    removeField(fldJoin);
    removeField(fldSpect);
    fldMenu = fldLoad = fldPause = fldTplDet = fldTplState = fldJoin = fldSpect = null;
    if (tab != 4) return;
    Config cfg = Config.getInstance();
    ConfigData.DiscordRpcConfig rpc = cfg.getDiscordRpcConfig();
    ConfigData.AdvancedOptions adv = rpc.advanced;
    ConfigData.PresenceTemplate tpl = rpc.templates.get(activeTpl);
    if (tpl == null) tpl = new ConfigData.PresenceTemplate(activeTpl);
    int x = bodyX() + ConfigUi.PAD;
    int y = bodyTop() + 34;
    int fw = bodyW() - ConfigUi.PAD * 2;
    fldMenu = addField(x, y + 10, fw, rpc.customMessages.getOrDefault("menu", "Browsing menus"));
    fldLoad = addField(x, y + 48, fw, rpc.customMessages.getOrDefault("loading", "Loading world..."));
    fldPause = addField(x, y + 86, fw, rpc.customMessages.getOrDefault("paused", "Game paused"));
    int y2 = y + 148 + ConfigUi.GAP + 38;
    fldTplDet = addField(x, y2 + 24, fw, tpl.details != null ? tpl.details : "");
    fldTplState = addField(x, y2 + 62, fw, tpl.state != null ? tpl.state : "");
    int y3 = y2 + 108 + ConfigUi.GAP + 34;
    fldJoin = addField(x, y3 + 10, fw, adv.joinButtonText);
    fldSpect = addField(x, y3 + 48, fw, adv.spectateButtonText);
  }

  private void syncFields() {
    if (tab != 4 || fldMenu == null) return;
    int x = bodyX() + ConfigUi.PAD;
    int y = bodyTop() - scroll;
    int fw = bodyW() - ConfigUi.PAD * 2;
    place(fldMenu, x, y + 34, fw);
    place(fldLoad, x, y + 72, fw);
    place(fldPause, x, y + 110, fw);
    int y2 = y + 148 + ConfigUi.GAP;
    place(fldTplDet, x, y2 + 62, fw);
    place(fldTplState, x, y2 + 100, fw);
    int y3 = y2 + 108 + ConfigUi.GAP;
    place(fldJoin, x, y3 + 44, fw);
    place(fldSpect, x, y3 + 82, fw);
    setFieldVisible(fldMenu);
    setFieldVisible(fldLoad);
    setFieldVisible(fldPause);
    setFieldVisible(fldTplDet);
    setFieldVisible(fldTplState);
    setFieldVisible(fldJoin);
    setFieldVisible(fldSpect);
  }

  private void place(EditBox box, int x, int y, int w) {
    box.setX(x);
    box.setY(y);
    box.setWidth(w);
  }

  private void setFieldVisible(EditBox box) {
    if (box == null) return;
    boolean vis = box.getY() + box.getHeight() > bodyTop() && box.getY() < bodyBottom();
    box.visible = vis;
    box.active = vis;
  }

  private EditBox addField(int x, int y, int w, String value) {
    PlainEditBox box = new PlainEditBox(font, x, y, w, 20);
    box.setMaxLength(120);
    box.setValue(value);
    addRenderableWidget(box);
    return box;
  }

  private void removeField(EditBox box) {
    if (box != null) removeWidget(box);
  }

  private void prefetchThumbs() {
    if (tab != 0) return;
    for (int i = 0; i < BG_ROWS; i++) {
      int idx = i + bgScroll;
      if (idx >= backgrounds.size()) break;
      resolveThumb(backgrounds.get(idx));
    }
  }

  private Identifier resolveThumb(String name) {
    Identifier src = thumbSrc.get(name);
    if (src == null) return null;
    Identifier cached = thumbTex.get(name);
    if (cached != null && BackgroundCache.isThumbnailLoaded(cached)) {
      return cached;
    }
    thumbTex.remove(name);
    Identifier key = ConfigThumb.load(src);
    if (key != null) thumbTex.put(name, key);
    return key;
  }

  private String creator(String name) {
    if (name.equals("default")) return "nokarin";
    return creators.computeIfAbsent(name, BackgroundRenderer::getExtensionCreator);
  }

  private void clampBgScroll() {
    bgScroll = Math.max(0, Math.min(bgScroll, Math.max(0, backgrounds.size() - BG_ROWS)));
  }

  private static int sliderVal(int mx, int x, int w, int min, int max) {
    return Math.round(min + ConfigUi.clamp01((mx - x) / (float) w) * (max - min));
  }

  private static String fmt(String raw) {
    if (raw == null || raw.isEmpty()) return raw;
    String s = raw.replace("_", " ").replace("-", " ");
    return Character.toUpperCase(s.charAt(0)) + s.substring(1);
  }

  private void exportConfig() {
    try {
      EXPORT_FILE.getParentFile().mkdirs();
      Config.getInstance().exportConfig(EXPORT_FILE);
      showStatus("Exported to config/horizonui/horizonui-export.json");
    } catch (IOException e) {
      showStatus("Export failed");
    }
  }

  private void importConfig() {
    try {
      if (!EXPORT_FILE.exists()) {
        showStatus("No export file found — export first");
        return;
      }
      Config.getInstance().importConfig(EXPORT_FILE);
      readConfig();
      rebuildFields();
      showStatus("Config imported");
    } catch (IOException e) {
      showStatus("Import failed");
    }
  }

  private void showStatus(String msg) {
    status = msg;
    statusUntil = System.currentTimeMillis() + 4000;
  }

  // Plain edit box

  private static final class PlainEditBox extends EditBox {
    PlainEditBox(Font font, int x, int y, int w, int h) {
      super(font, x, y, w, h, Component.empty());
      setBordered(false);
      setTextColor(0xFFFFFFFF);
      setTextColorUneditable(0xFFFFFFFF);
    }
  }
}
