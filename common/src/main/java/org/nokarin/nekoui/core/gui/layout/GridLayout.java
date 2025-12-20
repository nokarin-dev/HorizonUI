/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the NekoUI project.
 * <p>
 * ---
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or entity using the Project under this License.
 *    - "Background Assets" refers to visual background files (static or animated) supported by the Project via external resource packs.
 * <p>
 * 2. Grant of License:
 *    You are granted a personal, non-exclusive, non-transferable, and revocable license to use the Project strictly for **non-commercial** and **personal** purposes only, subject to the terms of this License.
 * <p>
 * 3. Restrictions:
 *    You May NOT:
 *    a. Sell, license, rent, or otherwise commercialize the Project or any modifications of it;
 *    b. Modify, decompile, reverse engineer, adapt, or create derivative works based on the Project (excluding Background Assets);
 *    c. Remove or alter any copyright notices;
 *    d. Redistribute the Project in any form except through official links as stated in Section 13;
 *    e. Use monetized links (e.g., ad shorteners, paid mirrors) to distribute the Project;
 *    f. Use the Project in any way that is unlawful, misleading, or harmful to the community or the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is intended for free, non-commercial use. Monetization (such as ads, subscriptions, or paid access) that relies directly on the Project is not allowed unless explicitly permitted in writing.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    NekoUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
 * <p>
 * 6. Ownership:
 *    All rights, title, and interest in the Project remain with the Author. This License grants usage rights only—it does not transfer ownership of the Project or any part thereof.
 * <p>
 * 7. Termination:
 *    This License remains valid only while You comply with its terms. If You violate any part of it (such as by redistributing or modifying the Project without permission), Your license will be considered **revoked immediately**. You must cease all use and delete all copies of the Project. Continued use or distribution after termination may result in takedown requests or legal action via platforms or applicable law. The Author may take appropriate action to enforce this.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" without warranty of any kind. The Author makes no guarantees of performance, stability, or fitness for any purpose.
 * <p>
 * 9. Limitation of Liability:
 *    The Author shall not be held liable for any damages (including data loss, system failure, or other consequences) resulting from the use of the Project.
 * <p>
 * 10. Governing Law:
 *    This Agreement is governed by the applicable laws of the Author's country (Indonesia) or the user’s local jurisdiction where appropriate.
 *    Legal disputes may be addressed through the terms of service of the hosting platform (e.g., Modrinth, CurseForge).
 * <p>
 * 11. Entire Agreement:
 *    This document constitutes the entire License agreement between You and the Author regarding the use of the Project.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right to update this License. Material changes will be announced at least 30 days in advance on official channels.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You may show the Project in videos, livestreams, or screenshots, as long as the Project is not the main monetized content.
 *    b. You may share the Project only by linking to the official pages (GitHub, Modrinth, CurseForge, etc.).
 *    c. Re-uploading the mod is prohibited unless authorized.
 *    d. Clear attribution to the Author ("nokarin") is required in any redistributable or public-facing content involving the Project.
 * <p>
 * 14. Contributor Exception
 *    This section applies only to the repository "NekoUI-Resources".
 * <p>
 *    a. You may contribute original assets to the `assets/` folder, such as translation files or UI variants.
 *    b. All contributions must be:
 *       - Free of third-party rights
 *       - Non-commercial
 *       - Compatible with the format and structure of the repository
 *    c. By submitting content, You agree that:
 *       - The Author has the right to use, modify, and publish your work as part of the Project
 *       - No compensation is owed beyond optional credit
 *    d. This section does **not** apply to the main NekoUI codebase or other repositories.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.core.gui.layout;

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

    // Add widget at next available position
    public GridLayout add(AbstractWidget widget) {
        return add(widget, items.size() / columns, items.size() % columns);
    }

    // Add widget at specific grid position
    public GridLayout add(AbstractWidget widget, int row, int col) {
        return add(widget, row, col, 1, 1, Spacing.none());
    }

    // Add widget with span and margin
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

    // Set padding around container
    public GridLayout padding(Spacing padding) {
        this.padding = padding;
        return this;
    }

    // Set cell sizing mode
    public GridLayout cellSizing(CellSizing sizing) {
        this.cellSizing = sizing;
        return this;
    }

    // Build and position all widgets
    public List<AbstractWidget> build(int screenWidth, int screenHeight) {
        if (items.isEmpty()) return List.of();

        // Calculate available space
        int availableWidth = screenWidth - padding.getHorizontal();
        int availableHeight = screenHeight - padding.getVertical();

        // Calculate cell dimensions
        int[] columnWidths = calculateColumnWidths(availableWidth);
        int[] rowHeights = calculateRowHeights(availableHeight);

        // Calculate total grid size
        int totalWidth = sum(columnWidths) + horizontalSpacing * (columns - 1);
        int totalHeight = sum(rowHeights) + verticalSpacing * (rows - 1);

        // Calculate starting position
        int startX = anchor.resolveX(screenWidth, totalWidth) + padding.getLeft();
        int startY = anchor.resolveY(screenHeight, totalHeight) + padding.getTop();

        // Position widgets
        List<AbstractWidget> widgets = new ArrayList<>();

        for (GridItem item : items) {
            // Calculate cell position
            int cellX = startX;
            for (int i = 0; i < item.col; i++) {
                cellX += columnWidths[i] + horizontalSpacing;
            }

            int cellY = startY;
            for (int i = 0; i < item.row; i++) {
                cellY += rowHeights[i] + verticalSpacing;
            }

            // Calculate cell size (including spans)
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

            // Apply margin
            int widgetX = cellX + item.margin.getLeft();
            int widgetY = cellY + item.margin.getTop();
            int widgetWidth = cellWidth - item.margin.getHorizontal();
            int widgetHeight = cellHeight - item.margin.getVertical();

            // Set widget position and size
            item.widget.setX(widgetX);
            item.widget.setY(widgetY);

            if (cellSizing == CellSizing.STRETCH) {
                item.widget.setWidth(widgetWidth);
                item.widget.setHeight(widgetHeight);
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
                // Find max width for each column
                for (GridItem item : items) {
                    if (item.colSpan == 1) {
                        int widgetWidth = item.widget.getWidth() + item.margin.getHorizontal();
                        widths[item.col] = Math.max(widths[item.col], widgetWidth);
                    }
                }
            }
            case STRETCH -> {
                // Distribute available space evenly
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
                // Find max height for each row
                for (GridItem item : items) {
                    if (item.rowSpan == 1) {
                        int widgetHeight = item.widget.getHeight() + item.margin.getVertical();
                        heights[item.row] = Math.max(heights[item.row], widgetHeight);
                    }
                }
            }
            case STRETCH -> {
                // Distribute available space evenly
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
