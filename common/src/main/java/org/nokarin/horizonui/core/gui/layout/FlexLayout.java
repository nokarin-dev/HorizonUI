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

        int flexUnit = 0;
        int totalSize = totalFixedSize;

        int startX, startY;

        if (isHorizontal) {
            if (anchor.isCenterX()) {
                startX = (screenWidth - totalSize) / 2;
            } else if (anchor == UIAnchor.TOP_RIGHT || anchor == UIAnchor.CENTER_RIGHT || anchor == UIAnchor.BOTTOM_RIGHT) {
                startX = screenWidth - totalSize - padding.getRight();
            } else {
                startX = padding.getLeft();
            }

            if (anchor.isCenterY()) {
                startY = (screenHeight - maxCrossSize) / 2;
            } else if (anchor == UIAnchor.BOTTOM_LEFT || anchor == UIAnchor.BOTTOM_CENTER || anchor == UIAnchor.BOTTOM_RIGHT) {
                startY = screenHeight - maxCrossSize - padding.getBottom();
            } else {
                startY = padding.getTop();
            }
        } else {
            if (anchor.isCenterX()) {
                startX = (screenWidth - maxCrossSize) / 2;
            } else if (anchor == UIAnchor.TOP_RIGHT || anchor == UIAnchor.CENTER_RIGHT || anchor == UIAnchor.BOTTOM_RIGHT) {
                startX = screenWidth - maxCrossSize - padding.getRight();
            } else {
                startX = padding.getLeft();
            }

            if (anchor.isCenterY()) {
                startY = (screenHeight - totalSize) / 2;
            } else if (anchor == UIAnchor.BOTTOM_LEFT || anchor == UIAnchor.BOTTOM_CENTER || anchor == UIAnchor.BOTTOM_RIGHT) {
                startY = screenHeight - totalSize - padding.getBottom();
            } else {
                startY = padding.getTop();
            }
        }

        int currentX = startX;
        int currentY = startY;

        List<AbstractWidget> widgets = new ArrayList<>();
        int availableWidth = screenWidth - padding.getHorizontal();
        int availableHeight = screenHeight - padding.getVertical();

        for (FlexItem item : items) {
            if (isHorizontal) {
                int widgetWidth = item.widget.getWidth();
                item.widget.setWidth(widgetWidth);
                item.widget.setX(currentX + item.margin.getLeft());

                int widgetY = applyCrossAxisAlignment(startY, maxCrossSize, item.widget.getHeight(),
                        item.margin, false);
                item.widget.setY(widgetY);

                currentX += widgetWidth + item.margin.getHorizontal() + spacing;
            } else {
                int widgetHeight = item.widget.getHeight();
                item.widget.setHeight(widgetHeight);
                item.widget.setY(currentY + item.margin.getTop());

                int widgetX = applyCrossAxisAlignment(startX, maxCrossSize, item.widget.getWidth(),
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
