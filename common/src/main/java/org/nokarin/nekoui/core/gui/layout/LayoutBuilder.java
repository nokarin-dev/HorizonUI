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
            config.widget.setHeight(height);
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
