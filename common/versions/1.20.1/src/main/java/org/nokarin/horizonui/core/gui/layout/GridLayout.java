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

public class GridLayout {
    private final List<GridItem> items = new ArrayList<>();
    private final int columns;
    private final int rows;
    private final int horizontalSpacing;
    private final int verticalSpacing;
    private final UIAnchor anchor;
    private Spacing padding = Spacing.none();
    private CellSizing cellSizing = CellSizing.UNIFORM;

    public enum CellSizing {
        UNIFORM,        // All cells same size
        AUTO,           // Size based on content
        STRETCH         // Fill available space
    }

    private static class GridItem {
        AbstractWidget widget;
        int row;
        int col;
        int rowSpan = 1;
        int colSpan = 1;
        Spacing margin = Spacing.none();
    }

    public GridLayout(UIAnchor anchor, int columns, int rows, int spacing) {
        this(anchor, columns, rows, spacing, spacing);
    }

    public GridLayout(UIAnchor anchor, int columns, int rows, int horizontalSpacing, int verticalSpacing) {
        this.anchor = anchor;
        this.columns = columns;
        this.rows = rows;
        this.horizontalSpacing = horizontalSpacing;
        this.verticalSpacing = verticalSpacing;
    }

    public GridLayout add(AbstractWidget widget) {
        return add(widget, items.size() / columns, items.size() % columns);
    }

    public GridLayout add(AbstractWidget widget, int row, int col) {
        return add(widget, row, col, 1, 1, Spacing.none());
    }

    public GridLayout add(AbstractWidget widget, int row, int col, int rowSpan, int colSpan, Spacing margin) {
        GridItem item = new GridItem();
        item.widget = widget;
        item.row = row;
        item.col = col;
        item.rowSpan = rowSpan;
        item.colSpan = colSpan;
        item.margin = margin;
        items.add(item);
        return this;
    }

    public GridLayout padding(Spacing padding) {
        this.padding = padding;
        return this;
    }

    public GridLayout cellSizing(CellSizing sizing) {
        this.cellSizing = sizing;
        return this;
    }

    public List<AbstractWidget> build(int screenWidth, int screenHeight) {
        if (items.isEmpty()) return List.of();

        int availableWidth = screenWidth - padding.getHorizontal();
        int availableHeight = screenHeight - padding.getVertical();

        int[] columnWidths = calculateColumnWidths(availableWidth);
        int[] rowHeights = calculateRowHeights(availableHeight);

        int totalWidth = sum(columnWidths) + horizontalSpacing * (columns - 1);
        int totalHeight = sum(rowHeights) + verticalSpacing * (rows - 1);

        int startX = anchor.resolveX(screenWidth, totalWidth) + padding.getLeft();
        int startY = anchor.resolveY(screenHeight, totalHeight) + padding.getTop();

        List<AbstractWidget> widgets = new ArrayList<>();

        for (GridItem item : items) {
            int cellX = startX;
            for (int i = 0; i < item.col; i++) {
                cellX += columnWidths[i] + horizontalSpacing;
            }

            int cellY = startY;
            for (int i = 0; i < item.row; i++) {
                cellY += rowHeights[i] + verticalSpacing;
            }

            int cellWidth = 0;
            for (int i = 0; i < item.colSpan && (item.col + i) < columns; i++) {
                cellWidth += columnWidths[item.col + i];
                if (i < item.colSpan - 1) cellWidth += horizontalSpacing;
            }

            int cellHeight = 0;
            for (int i = 0; i < item.rowSpan && (item.row + i) < rows; i++) {
                cellHeight += rowHeights[item.row + i];
                if (i < item.rowSpan - 1) cellHeight += verticalSpacing;
            }

            int widgetX = cellX + item.margin.getLeft();
            int widgetY = cellY + item.margin.getTop();
            int widgetWidth = cellWidth - item.margin.getHorizontal();
            int widgetHeight = cellHeight - item.margin.getVertical();

            item.widget.setX(widgetX);
            item.widget.setY(widgetY);

            if (cellSizing == CellSizing.STRETCH) {
                item.widget.setWidth(widgetWidth);
//                item.widget.setHeight(widgetHeight);
            }

            widgets.add(item.widget);
        }

        return widgets;
    }

    private int[] calculateColumnWidths(int availableWidth) {
        int[] widths = new int[columns];

        switch (cellSizing) {
            case UNIFORM -> {
                int totalSpacing = horizontalSpacing * (columns - 1);
                int cellWidth = (availableWidth - totalSpacing) / columns;
                for (int i = 0; i < columns; i++) {
                    widths[i] = cellWidth;
                }
            }
            case AUTO -> {
                for (GridItem item : items) {
                    if (item.colSpan == 1) {
                        int widgetWidth = item.widget.getWidth() + item.margin.getHorizontal();
                        widths[item.col] = Math.max(widths[item.col], widgetWidth);
                    }
                }
            }
            case STRETCH -> {
                int totalSpacing = horizontalSpacing * (columns - 1);
                int cellWidth = (availableWidth - totalSpacing) / columns;
                for (int i = 0; i < columns; i++) {
                    widths[i] = cellWidth;
                }
            }
        }

        return widths;
    }

    private int[] calculateRowHeights(int availableHeight) {
        int[] heights = new int[rows];

        switch (cellSizing) {
            case UNIFORM -> {
                int totalSpacing = verticalSpacing * (rows - 1);
                int cellHeight = (availableHeight - totalSpacing) / rows;
                for (int i = 0; i < rows; i++) {
                    heights[i] = cellHeight;
                }
            }
            case AUTO -> {
                for (GridItem item : items) {
                    if (item.rowSpan == 1) {
                        int widgetHeight = item.widget.getHeight() + item.margin.getVertical();
                        heights[item.row] = Math.max(heights[item.row], widgetHeight);
                    }
                }
            }
            case STRETCH -> {
                int totalSpacing = verticalSpacing * (rows - 1);
                int cellHeight = (availableHeight - totalSpacing) / rows;
                for (int i = 0; i < rows; i++) {
                    heights[i] = cellHeight;
                }
            }
        }

        return heights;
    }

    private int sum(int[] array) {
        int total = 0;
        for (int value : array) {
            total += value;
        }
        return total;
    }
}
