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

public class LayoutBuilder {
    private final List<WidgetConfig> widgetConfigs = new ArrayList<>();
    private Spacing containerPadding = Spacing.none();
    private int screenWidth;
    private int screenHeight;

    public static class WidgetConfig {
        AbstractWidget widget;
        LayoutConstraint x;
        LayoutConstraint y;
        LayoutConstraint width;
        LayoutConstraint height;
        Spacing margin = Spacing.none();
        Alignment horizontalAlign = Alignment.START;
        Alignment verticalAlign = Alignment.START;

        public enum Alignment {
            START, CENTER, END
        }
    }

    public LayoutBuilder() {}

    // Add a widget with constraints
    public WidgetBuilder addWidget(AbstractWidget widget) {
        return new WidgetBuilder(this, widget);
    }

    // Set container padding/
    public LayoutBuilder padding(Spacing padding) {
        this.containerPadding = padding;
        return this;
    }

    // Build and position all widgets
    public List<AbstractWidget> build(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        List<AbstractWidget> widgets = new ArrayList<>();

        for (WidgetConfig config : widgetConfigs) {
            positionWidget(config);
            widgets.add(config.widget);
        }

        return widgets;
    }

    private void positionWidget(WidgetConfig config) {
        // Calculate available space considering container padding
        int availableWidth = screenWidth - containerPadding.getHorizontal();
        int availableHeight = screenHeight - containerPadding.getVertical();

        // Resolve width and height first
        int width = config.width != null
                ? config.width.resolve(availableWidth - config.margin.getHorizontal(), config.widget.getWidth(), true)
                : config.widget.getWidth();

        int height = config.height != null
                ? config.height.resolve(availableHeight - config.margin.getVertical(), config.widget.getHeight(), false)
                : config.widget.getHeight();

        // Update widget size if needed
        if (config.width != null || config.height != null) {
            config.widget.setWidth(width);
//            config.widget.setHeight(height);
        }

        // Resolve X position
        int x = containerPadding.getLeft() + config.margin.getLeft();
        if (config.x != null) {
            int resolvedX = config.x.resolve(availableWidth, width, true);
            x = resolvedX + config.margin.getLeft();
        }

        // Apply horizontal alignment
        x = applyHorizontalAlignment(x, width, availableWidth, config.horizontalAlign, config.margin);

        // Resolve Y position
        int y = containerPadding.getTop() + config.margin.getTop();
        if (config.y != null) {
            int resolvedY = config.y.resolve(availableHeight, height, false);
            y = resolvedY + config.margin.getTop();
        }

        // Apply vertical alignment
        y = applyVerticalAlignment(y, height, availableHeight, config.verticalAlign, config.margin);

        // Set final position
        config.widget.setX(x);
        config.widget.setY(y);
    }

    private int applyHorizontalAlignment(int x, int width, int availableWidth, WidgetConfig.Alignment align, Spacing margin) {
        return switch (align) {
            case START -> x;
            case CENTER -> containerPadding.getLeft() + (availableWidth - width) / 2;
            case END -> screenWidth - containerPadding.getRight() - margin.getRight() - width;
        };
    }

    private int applyVerticalAlignment(int y, int height, int availableHeight, WidgetConfig.Alignment align, Spacing margin) {
        return switch (align) {
            case START -> y;
            case CENTER -> containerPadding.getTop() + (availableHeight - height) / 2;
            case END -> screenHeight - containerPadding.getBottom() - margin.getBottom() - height;
        };
    }

    // Builder for individual widget configuration
    public static class WidgetBuilder {
        private final LayoutBuilder parent;
        private final WidgetConfig config;

        WidgetBuilder(LayoutBuilder parent, AbstractWidget widget) {
            this.parent = parent;
            this.config = new WidgetConfig();
            this.config.widget = widget;
        }

        public WidgetBuilder x(LayoutConstraint constraint) {
            config.x = constraint;
            return this;
        }

        public WidgetBuilder y(LayoutConstraint constraint) {
            config.y = constraint;
            return this;
        }

        public WidgetBuilder width(LayoutConstraint constraint) {
            config.width = constraint;
            return this;
        }

        public WidgetBuilder height(LayoutConstraint constraint) {
            config.height = constraint;
            return this;
        }

        public WidgetBuilder margin(Spacing margin) {
            config.margin = margin;
            return this;
        }

        public WidgetBuilder alignHorizontal(WidgetConfig.Alignment alignment) {
            config.horizontalAlign = alignment;
            return this;
        }

        public WidgetBuilder alignVertical(WidgetConfig.Alignment alignment) {
            config.verticalAlign = alignment;
            return this;
        }

        public WidgetBuilder center() {
            config.horizontalAlign = WidgetConfig.Alignment.CENTER;
            config.verticalAlign = WidgetConfig.Alignment.CENTER;
            return this;
        }

        public LayoutBuilder add() {
            parent.widgetConfigs.add(config);
            return parent;
        }
    }
}
