/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import org.nokarin.horizonui.utils.McCompat;

/** Correct GuiGraphicsExtractor texture draws for dynamic textures. */
public final class GfxBlit {
  private GfxBlit() {}

  /** Draw a texture region scaled to the destination size. */
  public static void blitRegion(GuiGraphicsExtractor g, Identifier tex,
                                int x, int y, int dw, int dh, int tw, int th) {
    if (tw <= 0 || th <= 0 || dw <= 0 || dh <= 0) return;
    McCompat.blitTexture(g, tex, x, y, dw, dh, tw, th);
  }

  public static void stretch(GuiGraphicsExtractor g, Identifier tex,
                             int x, int y, int dw, int dh, int tw, int th) {
    if (tw <= 0 || th <= 0 || dw <= 0 || dh <= 0) return;
    McCompat.enableBlend();
    McCompat.defaultBlendFunc();
    McCompat.setShaderColor(1f, 1f, 1f, 1f);
    blitRegion(g, tex, x, y, dw, dh, tw, th);
  }

  /** Scale to fill the target rect, cropping overflow (centered). */
  public static void cover(GuiGraphicsExtractor g, Identifier tex,
                           int x, int y, int dw, int dh, int tw, int th) {
    if (tw <= 0 || th <= 0 || dw <= 0 || dh <= 0) return;
    float scale = Math.max(dw / (float) tw, dh / (float) th);
    int sw = Math.max(1, Math.round(tw * scale));
    int sh = Math.max(1, Math.round(th * scale));
    int sx = x + (dw - sw) / 2;
    int sy = y + (dh - sh) / 2;
    stretch(g, tex, sx, sy, sw, sh, tw, th);
  }
}
