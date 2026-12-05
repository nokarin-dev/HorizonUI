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
        return resolveX(screenWidth, elementWidth, 8);
    }

    public int resolveX(int screenWidth, int elementWidth, int padding) {
        return switch (this) {
            case TOP_CENTER, CENTER, BOTTOM_CENTER -> (screenWidth - elementWidth) / 2;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> screenWidth - elementWidth - padding;
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> padding;
        };
    }

    public int resolveY(int screenHeight, int elementHeight) {
        return resolveY(screenHeight, elementHeight, 8);
    }

    public int resolveY(int screenHeight, int elementHeight, int padding) {
        return switch (this) {
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> (screenHeight - elementHeight) / 2;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> screenHeight - elementHeight - padding;
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> padding;
        };
    }

    public boolean isCenterX() {
        return this == TOP_CENTER || this == CENTER || this == BOTTOM_CENTER;
    }

    public boolean isCenterY() {
        return this == CENTER_LEFT || this == CENTER || this == CENTER_RIGHT;
    }

    public boolean isFullyCenter() {
        return this == CENTER;
    }
}