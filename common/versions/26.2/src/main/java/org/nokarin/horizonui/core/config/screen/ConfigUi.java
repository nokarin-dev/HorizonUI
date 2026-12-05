/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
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
