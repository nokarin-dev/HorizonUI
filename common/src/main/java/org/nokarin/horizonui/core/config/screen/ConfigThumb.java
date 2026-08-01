/**
 * All Rights Reserved
 * <p>
 * Copyright © 2026 by nokarin. All Rights Reserved.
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
