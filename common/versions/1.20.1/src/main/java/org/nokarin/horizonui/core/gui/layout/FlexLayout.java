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
//                item.widget.setHeight(widgetHeight);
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
