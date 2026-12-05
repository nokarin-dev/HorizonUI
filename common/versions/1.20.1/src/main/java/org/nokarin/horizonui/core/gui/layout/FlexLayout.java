/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.layout;

import net.minecraft.client.gui.components.AbstractWidget;

import java.util.ArrayList;
import java.util.List;

public class FlexLayout {
    private final List<FlexItem> items = new ArrayList<>();
    private final Direction direction;
    private final Alignment mainAxisAlignment;
    private final Alignment crossAxisAlignment;
    private final int spacing;
    private final UIAnchor anchor;
    private Spacing padding = Spacing.none();

    public enum Direction {
        ROW,        // Horizontal
        COLUMN,     // Vertical
        ROW_REVERSE,
        COLUMN_REVERSE,
    }

    public enum Alignment {
        START,      // Top/Left
        CENTER,     // Center
        END,        // Bottom/Right
        SPACE_BETWEEN,
        SPACE_AROUND,
        SPACE_EVENLY,
    }

    private static class FlexItem {
        AbstractWidget widget;
        int flexGrow = 0;
        int flexShrink = 1;
        Integer flexBasis = null;
        Spacing margin = Spacing.none();
    }

    public FlexLayout(Direction direction, UIAnchor anchor, int spacing) {
        this.direction = direction;
        this.anchor = anchor;
        this.spacing = spacing;
        this.mainAxisAlignment = Alignment.START;
        this.crossAxisAlignment = Alignment.START;
    }

    public FlexLayout(Direction direction, UIAnchor anchor, int spacing, Alignment mainAxis, Alignment crossAxis) {
        this.direction = direction;
        this.anchor = anchor;
        this.spacing = spacing;
        this.mainAxisAlignment = mainAxis;
        this.crossAxisAlignment = crossAxis;
    }

    public FlexLayout add(AbstractWidget widget) {
        return add(widget, 0, Spacing.none());
    }

    public FlexLayout add(AbstractWidget widget, int flexGrow) {
        return add(widget, flexGrow, Spacing.none());
    }

    public FlexLayout add(AbstractWidget widget, int flexGrow, Spacing margin) {
        FlexItem item = new FlexItem();
        item.widget = widget;
        item.flexGrow = flexGrow;
        item.margin = margin;
        items.add(item);
        return this;
    }

    public FlexLayout padding(Spacing padding) {
        this.padding = padding;
        return this;
    }

    public FlexLayout wrap(boolean wrap) {
        return this;
    }

    public List<AbstractWidget> build(int screenWidth, int screenHeight) {
        if (items.isEmpty()) return List.of();

        boolean isHorizontal = direction == Direction.ROW || direction == Direction.ROW_REVERSE;

        int availableWidth = screenWidth - padding.getHorizontal();
        int availableHeight = screenHeight - padding.getVertical();

        int totalFixedSize = 0;
        int totalFlexGrow = 0;
        int maxCrossSize = 0;

        for (FlexItem item : items) {
            if (isHorizontal) {
                totalFixedSize += item.widget.getWidth() + item.margin.getHorizontal();
                maxCrossSize = Math.max(maxCrossSize, item.widget.getHeight() + item.margin.getVertical());
            } else {
                totalFixedSize += item.widget.getHeight() + item.margin.getVertical();
                maxCrossSize = Math.max(maxCrossSize, item.widget.getWidth() + item.margin.getHorizontal());
            }
            totalFlexGrow += item.flexGrow;
        }

        int totalSpacing = spacing * (items.size() - 1);
        totalFixedSize += totalSpacing;

        int availableMainSize = isHorizontal ? availableWidth : availableHeight;
        int flexSpace = Math.max(0, availableMainSize - totalFixedSize);
        int flexUnit = totalFlexGrow > 0 ? flexSpace / totalFlexGrow : 0;

        int totalSize = totalFixedSize + (flexUnit * totalFlexGrow);
        int startX, startY;

        if (isHorizontal) {
            startX = anchor.resolveX(screenWidth, totalSize) + padding.getLeft();
            startY = anchor.resolveY(screenHeight, maxCrossSize) + padding.getTop();
        } else {
            startX = anchor.resolveX(screenWidth, maxCrossSize) + padding.getLeft();
            startY = anchor.resolveY(screenHeight, totalSize) + padding.getTop();
        }

        startX = applyMainAxisAlignment(startX, availableWidth, totalSize, isHorizontal);
        startY = applyMainAxisAlignment(startY, availableHeight, totalSize, !isHorizontal);

        int currentX = startX;
        int currentY = startY;

        List<AbstractWidget> widgets = new ArrayList<>();

        for (FlexItem item : items) {
            int extraSize = item.flexGrow * flexUnit;

            if (isHorizontal) {
                int widgetWidth = item.widget.getWidth() + extraSize;
                item.widget.setWidth(widgetWidth);
                item.widget.setX(currentX + item.margin.getLeft());

                int widgetY = applyCrossAxisAlignment(currentY, availableHeight, item.widget.getHeight(),
                        item.margin, false);
                item.widget.setY(widgetY);

                currentX += widgetWidth + item.margin.getHorizontal() + spacing;
            } else {
                int widgetHeight = item.widget.getHeight() + extraSize;
//                item.widget.setHeight(widgetHeight);
                item.widget.setY(currentY + item.margin.getTop());

                int widgetX = applyCrossAxisAlignment(currentX, availableWidth, item.widget.getWidth(),
                        item.margin, true);
                item.widget.setX(widgetX);

                currentY += widgetHeight + item.margin.getVertical() + spacing;
            }

            widgets.add(item.widget);
        }

        if (direction == Direction.ROW_REVERSE || direction == Direction.COLUMN_REVERSE) {
            reversePositions(widgets, isHorizontal, startX, startY, totalSize);
        }

        return widgets;
    }

    private int applyMainAxisAlignment(int start, int available, int total, boolean apply) {
        if (!apply) return start;

        return switch (mainAxisAlignment) {
            case START -> start;
            case CENTER -> start + (available - total) / 2;
            case END -> start + (available - total);
            case SPACE_BETWEEN, SPACE_AROUND, SPACE_EVENLY -> start;
        };
    }

    private int applyCrossAxisAlignment(int start, int available, int size, Spacing margin, boolean isHorizontal) {
        int marginSize = isHorizontal ? margin.getHorizontal() : margin.getVertical();
        int marginStart = isHorizontal ? margin.getLeft() : margin.getTop();

        return switch (crossAxisAlignment) {
            case CENTER -> start + (available - size - marginSize) / 2 + marginStart;
            case END -> start + available - size - (isHorizontal ? margin.getRight() : margin.getBottom());
            default -> start + marginStart;
        };
    }

    private void reversePositions(List<AbstractWidget> widgets, boolean isHorizontal, int start, int startY, int totalSize) {
        for (AbstractWidget widget : widgets) {
            if (isHorizontal) {
                int currentX = widget.getX();
                int newX = start + (totalSize - (currentX - start) - widget.getWidth());
                widget.setX(newX);
            } else {
                int currentY = widget.getY();
                int newY = startY + (totalSize - (currentY - startY) - widget.getHeight());
                widget.setY(newY);
            }
        }
    }
}
