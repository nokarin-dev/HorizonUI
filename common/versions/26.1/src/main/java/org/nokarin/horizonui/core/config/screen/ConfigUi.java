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

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Plain semi-transparent black UI primitives for the config screen. */
public final class ConfigUi {
  public static final int OVERLAY = 0x40000000;
  public static final int BG = 0x59000000;
  public static final int BG_DARK = 0x66000000;
  public static final int BG_ROW = 0x4D000000;
  public static final int BG_ROW_HOVER = 0x59000000;
  public static final int BG_ROW_SEL = 0x66000000;
  public static final int BG_INPUT = 0x4D000000;
  public static final int BG_INPUT_FOCUS = 0x59000000;
  public static final int THUMB_PLACEHOLDER = 0xFF333333;
  public static final int TEXT = 0xFFFFFFFF;
  public static final int TEXT_DIM = 0xFFCCCCCC;
  public static final int ACCENT = 0xFF8BA4FF;
  public static final int ACCENT_BTN = 0xFF5B78E8;
  public static final int ACCENT_BTN_HOV = 0xFF6A88F0;
  public static final int TOGGLE_ON = 0xFF5B78E8;
  public static final int TOGGLE_OFF = 0xFF333333;
  public static final int TRACK = 0xCC222222;

  public static final int ROW_H = 28;
  public static final int BTN_H = 24;
  public static final int TOGGLE_W = 38;
  public static final int TOGGLE_H = 20;
  public static final int PAD = 12;
  public static final int GAP = 8;

  private ConfigUi() {}

  public static void rect(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
    if (w <= 0 || h <= 0) return;
    g.fill(x, y, x + w, y + h, color);
  }

  public static void title(Font font, GuiGraphicsExtractor g, String text, int x, int y) {
    g.text(font, text, x, y, TEXT);
  }

  public static void label(Font font, GuiGraphicsExtractor g, String text, int x, int y) {
    g.text(font, text, x, y, TEXT_DIM);
  }

  public static void text(Font font, GuiGraphicsExtractor g, String text, int x, int y) {
    g.text(font, text, x, y, TEXT);
  }

  public static void hint(Font font, GuiGraphicsExtractor g, String text, int x, int y) {
    g.text(font, text, x, y, TEXT_DIM);
  }

  public static void inputBg(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean focused) {
    rect(g, x, y, w, h, focused ? BG_INPUT_FOCUS : BG_INPUT);
  }

  public static void button(Font font, GuiGraphicsExtractor g, int x, int y, int w, int h,
                            String label, boolean primary, boolean hovered) {
    int bg = primary ? (hovered ? ACCENT_BTN_HOV : ACCENT_BTN) : (hovered ? BG_ROW_HOVER : BG_ROW);
    rect(g, x, y, w, h, bg);
    int tw = font.width(label);
    g.text(font, label, x + (w - tw) / 2, y + (h - font.lineHeight) / 2, TEXT);
  }

  public static void tab(Font font, GuiGraphicsExtractor g, int x, int y, int w, int h,
                         String label, boolean active, boolean hovered) {
    int bg = active ? BG_ROW_SEL : hovered ? BG_ROW_HOVER : BG_ROW;
    rect(g, x, y, w, h, bg);
    g.text(font, label, x + PAD, y + (h - font.lineHeight) / 2, TEXT);
  }

  public static void chip(Font font, GuiGraphicsExtractor g, int x, int y, int w, int h,
                          String label, boolean selected, boolean hovered) {
    int bg = selected ? BG_ROW_SEL : hovered ? BG_ROW_HOVER : BG_ROW;
    rect(g, x, y, w, h, bg);
    int tw = font.width(label);
    g.text(font, label, x + (w - tw) / 2, y + (h - font.lineHeight) / 2, TEXT);
  }

  public static void toggle(Font font, GuiGraphicsExtractor g, int x, int y, int w,
                            String label, boolean on, boolean hovered) {
    rect(g, x, y, w, ROW_H, BG_ROW);
    g.text(font, label, x + PAD, y + (ROW_H - font.lineHeight) / 2, TEXT);
    int tx = x + w - TOGGLE_W;
    int ty = y + (ROW_H - TOGGLE_H) / 2;
    rect(g, tx, ty, TOGGLE_W, TOGGLE_H, on ? TOGGLE_ON : (hovered ? 0xFF444444 : TOGGLE_OFF));
    int knobX = on ? tx + TOGGLE_W - TOGGLE_H + 2 : tx + 2;
    rect(g, knobX, ty + 2, TOGGLE_H - 4, TOGGLE_H - 4, on ? TEXT : TEXT_DIM);
  }

  public static void slider(Font font, GuiGraphicsExtractor g, int x, int y, int w,
                            String label, String value, float t, boolean active) {
    g.text(font, label, x, y, TEXT);
    int vw = font.width(value);
    g.text(font, value, x + w - vw, y, ACCENT);
    int sy = y + font.lineHeight + 6;
    rect(g, x, sy, w, 4, TRACK);
    int fill = Math.max(4, Math.round(w * t));
    rect(g, x, sy, fill, 4, ACCENT_BTN);
    int thumbX = x + Math.round(w * t) - 3;
    rect(g, thumbX, sy - 2, 6, 8, active ? ACCENT : ACCENT_BTN);
  }

  public static boolean in(int mx, int my, int x, int y, int w, int h) {
    return mx >= x && mx < x + w && my >= y && my < y + h;
  }

  public static float clamp01(float v) {
    return Math.max(0f, Math.min(1f, v));
  }
}
