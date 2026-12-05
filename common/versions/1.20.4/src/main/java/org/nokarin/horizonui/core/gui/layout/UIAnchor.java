/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.layout;

public enum UIAnchor {
    TOP_LEFT,
    TOP_CENTER,
    TOP_RIGHT,
    CENTER_LEFT,
    CENTER,
    CENTER_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_CENTER,
    BOTTOM_RIGHT;

    public int resolveX(int screenWidth, int elementWidth) {
        return switch (this) {
            case TOP_CENTER, CENTER, BOTTOM_CENTER -> (screenWidth - elementWidth) / 2;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> screenWidth - elementWidth - 8;
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> 8;
        };
    }

    public int resolveY(int screenHeight, int elementHeight) {
        return switch (this) {
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> (screenHeight - elementHeight) / 2;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> screenHeight - elementHeight - 8;
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> 8;
        };
    }
}