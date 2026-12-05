/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.config.screen;

import java.util.ArrayList;
import java.util.List;

/** Simple click-region registry for custom config UI. */
final class ConfigHits {
  private final List<Entry> entries = new ArrayList<>();

  void clear() {
    entries.clear();
  }

  void add(int x, int y, int w, int h, Runnable action) {
    if (w > 0 && h > 0) entries.add(new Entry(x, y, w, h, action));
  }

  void addClipped(int x, int y, int w, int h, int clipTop, int clipBottom, Runnable action) {
    if (y >= clipBottom || y + h <= clipTop) return;
    int cy = Math.max(y, clipTop);
    int ch = Math.min(y + h, clipBottom) - cy;
    if (ch > 0) add(x, cy, w, ch, action);
  }

  boolean click(int mx, int my) {
    for (Entry e : entries) {
      if (ConfigUi.in(mx, my, e.x, e.y, e.w, e.h)) {
        e.action.run();
        return true;
      }
    }
    return false;
  }

  private record Entry(int x, int y, int w, int h, Runnable action) {}
}
