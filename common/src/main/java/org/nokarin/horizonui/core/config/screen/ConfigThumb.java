/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.config.screen;

import org.nokarin.horizonui.core.background.cache.BackgroundCache;
import org.nokarin.horizonui.utils.GfxBlit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Loads and draws background list thumbnails. */
final class ConfigThumb {
  private ConfigThumb() {}

  static ResourceLocation load(ResourceLocation source) {
    if (source == null) return null;
    return BackgroundCache.requestThumbnail(source);
  }

  static void draw(GuiGraphics g, ResourceLocation key, int x, int y, int w, int h) {
    if (key == null || !BackgroundCache.isThumbnailLoaded(key)) {
      ConfigUi.rect(g, x, y, w, h, ConfigUi.THUMB_PLACEHOLDER);
      return;
    }
    int tw = BackgroundCache.textureWidth(key);
    int th = BackgroundCache.textureHeight(key);
    if (tw <= 0 || th <= 0) {
      ConfigUi.rect(g, x, y, w, h, ConfigUi.THUMB_PLACEHOLDER);
      return;
    }
    GfxBlit.cover(g, key, x, y, w, h, tw, th);
  }
}
