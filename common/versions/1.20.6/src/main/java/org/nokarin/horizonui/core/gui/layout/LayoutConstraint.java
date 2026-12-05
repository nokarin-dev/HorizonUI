/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.layout;

import net.minecraft.client.gui.components.AbstractWidget;

public class LayoutConstraint {
    private final ConstraintType type;
    private final float value;
    private final AbstractWidget relativeWidget;

    public enum ConstraintType {
        FIXED,          // Fixed pixel value
        PERCENTAGE,     // Percentage of parent (0.0 - 1.0)
        RELATIVE_START, // Relative to another widget's start
        RELATIVE_END,   // Relative to another widget's end
        CENTER,         // Center in parent
        FILL,           // Fill available space
        WRAP_CONTENT,   // Size based on content
    }

    private LayoutConstraint(ConstraintType type, float value, AbstractWidget relativeWidget) {
        this.type = type;
        this.value = value;
        this.relativeWidget = relativeWidget;
    }

    public static LayoutConstraint fixed(int pixels) {
        return new LayoutConstraint(ConstraintType.FIXED, pixels, null);
    }

    public static LayoutConstraint percentage(float percent) {
        return new LayoutConstraint(ConstraintType.PERCENTAGE, percent, null);
    }

    public static LayoutConstraint relativeStart(AbstractWidget widget, int offset) {
        return new LayoutConstraint(ConstraintType.RELATIVE_START, offset, widget);
    }

    public static LayoutConstraint relativeEnd(AbstractWidget widget, int offset) {
        return new LayoutConstraint(ConstraintType.RELATIVE_END, offset, widget);
    }

    public static LayoutConstraint center() {
        return new LayoutConstraint(ConstraintType.CENTER, 0, null);
    }

    public static LayoutConstraint fill() {
        return new LayoutConstraint(ConstraintType.FILL, 0, null);
    }

    public static LayoutConstraint wrapContent() {
        return new LayoutConstraint(ConstraintType.WRAP_CONTENT, 0, null);
    }

    public int resolve(int parentSize, int contentSize, boolean isHorizontal) {
        return switch (type) {
            case FIXED -> (int) value;
            case PERCENTAGE -> (int) (parentSize * value);
            case CENTER -> (parentSize - contentSize) / 2;
            case FILL -> parentSize;
            case WRAP_CONTENT -> contentSize;
            case RELATIVE_START -> {
                if (relativeWidget == null) yield 0;
                yield (isHorizontal ? relativeWidget.getX() : relativeWidget.getY()) + (int) value;
            }
            case RELATIVE_END -> {
                if (relativeWidget == null) yield 0;
                int widgetEnd = isHorizontal
                        ? relativeWidget.getX() + relativeWidget.getWidth()
                        : relativeWidget.getY() + relativeWidget.getHeight();
                yield widgetEnd + (int) value;
            }
        };
    }

    public ConstraintType getType() {
        return type;
    }

    public float getValue() {
        return value;
    }

    public AbstractWidget getRelativeWidget() {
        return relativeWidget;
    }
}

