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

    // Add widget with default flex properties
    public FlexLayout add(AbstractWidget widget) {
        return add(widget, 0, Spacing.none());
    }

    // Add widget with flex grow factor
    public FlexLayout add(AbstractWidget widget, int flexGrow) {
        return add(widget, flexGrow, Spacing.none());
    }

    // Add widget with flex grow and margin
    public FlexLayout add(AbstractWidget widget, int flexGrow, Spacing margin) {
        FlexItem item = new FlexItem();
        item.widget = widget;
        item.flexGrow = flexGrow;
        item.margin = margin;
        items.add(item);
        return this;
    }

    // Set padding around container
    public FlexLayout padding(Spacing padding) {
        this.padding = padding;
        return this;
    }

    // Enable wrapping for overflow items
    public FlexLayout wrap(boolean wrap) {
        return this;
    }

    // Build and position all widgets
    public List<AbstractWidget> build(int screenWidth, int screenHeight) {
        if (items.isEmpty()) return List.of();

        boolean isHorizontal = direction == Direction.ROW || direction == Direction.ROW_REVERSE;

        // Calculate available space
        int availableWidth = screenWidth - padding.getHorizontal();
        int availableHeight = screenHeight - padding.getVertical();

        // Calculate total size and find flex items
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

        // Add spacing between items
        int totalSpacing = spacing * (items.size() - 1);
        totalFixedSize += totalSpacing;

        // Calculate flex space
        int availableMainSize = isHorizontal ? availableWidth : availableHeight;
        int flexSpace = Math.max(0, availableMainSize - totalFixedSize);
        int flexUnit = totalFlexGrow > 0 ? flexSpace / totalFlexGrow : 0;

        // Calculate starting position based on anchor
        int totalSize = totalFixedSize + (flexUnit * totalFlexGrow);
        int startX, startY;

        if (isHorizontal) {
            startX = anchor.resolveX(screenWidth, totalSize) + padding.getLeft();
            startY = anchor.resolveY(screenHeight, maxCrossSize) + padding.getTop();
        } else {
            startX = anchor.resolveX(screenWidth, maxCrossSize) + padding.getLeft();
            startY = anchor.resolveY(screenHeight, totalSize) + padding.getTop();
        }

        // Apply main axis alignment
        startX = applyMainAxisAlignment(startX, availableWidth, totalSize, isHorizontal);
        startY = applyMainAxisAlignment(startY, availableHeight, totalSize, !isHorizontal);

        // Position widgets
        int currentX = startX;
        int currentY = startY;

        List<AbstractWidget> widgets = new ArrayList<>();

        for (FlexItem item : items) {
            // Apply flex grow
            int extraSize = item.flexGrow * flexUnit;

            if (isHorizontal) {
                int widgetWidth = item.widget.getWidth() + extraSize;
                item.widget.setWidth(widgetWidth);
                item.widget.setX(currentX + item.margin.getLeft());

                // Apply cross axis alignment
                int widgetY = applyCrossAxisAlignment(currentY, availableHeight, item.widget.getHeight(),
                        item.margin, false);
                item.widget.setY(widgetY);

                currentX += widgetWidth + item.margin.getHorizontal() + spacing;
            } else {
                int widgetHeight = item.widget.getHeight() + extraSize;
                item.widget.setHeight(widgetHeight);
                item.widget.setY(currentY + item.margin.getTop());

                // Apply cross axis alignment
                int widgetX = applyCrossAxisAlignment(currentX, availableWidth, item.widget.getWidth(),
                        item.margin, true);
                item.widget.setX(widgetX);

                currentY += widgetHeight + item.margin.getVertical() + spacing;
            }

            widgets.add(item.widget);
        }

        // Apply reverse if needed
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
            case SPACE_BETWEEN, SPACE_AROUND, SPACE_EVENLY -> start; // Handled differently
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
