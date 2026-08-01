/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 *    - "Background Assets" refers to visual background files (static or animated) used by the Project, whether bundled or provided separately via external resource packs.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project, excluding Background Assets;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    The Project is an independent creation and is not affiliated with, endorsed by, or associated with any third-party game, company, or brand. Any external assets (including custom backgrounds) created or used by users are the sole responsibility of their respective creators.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This License remains in effect as long as You follow all terms stated herein. If You violate any part of this License — including but not limited to modifying or redistributing the Project without permission — Your right to use the Project will be considered terminated. You must then immediately stop using the Project and delete all copies in your possession. Continued use or public distribution of the Project after your rights have been terminated will be considered a violation of copyright law and may result in reporting or legal action. The Author reserves the right to take appropriate action if the License is violated.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" and "AS AVAILABLE" without warranty of any kind, either express or implied, including but not limited to the implied warranties of merchantability, fitness for a particular purpose, or non-infringement. The Author does not warrant that the Project will meet Your requirements, operate without interruption, or be free of errors.
 * <p>
 * 9. Limitation of Liability:
 *    In no event shall the Author be liable for any damages whatsoever (including, without limitation, direct, indirect, incidental, consequential, special, or exemplary damages, or damages for loss of profits, revenue, data, or use) arising out of or in connection with the Project or this Agreement, whether in an action of contract, tort (including negligence), strict liability, or otherwise, even if advised of the possibility of such damages.
 * <p>
 * 10. Governing Law:
 *    This Agreement shall be governed by and construed in accordance with the laws of Indonesia, without regard to its conflict of laws principles. Any legal action or proceeding arising under this Agreement will be brought exclusively in the federal or state courts located in Indonesia.
 * <p>
 * 11. Entire Agreement:
 *    This Agreement constitutes the entire agreement between You and the Author regarding the use of the Project and supersedes all prior and contemporaneous written or oral agreements between You and the Author.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right, at its sole discretion, to modify or replace this Agreement at any time. If a revision is material, the Author will provide at least 30 days' notice prior to any new terms taking effect. What constitutes a material change will be determined at the Author’s sole discretion.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You are allowed to use and display the Project (including in screenshots, videos, and livestreams) for content creation purposes such as YouTube videos, Twitch streams, or similar, as long as the content is not monetizing the Project directly (e.g., charging access to the mod or using the mod as the main revenue driver).
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official HorizonUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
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
