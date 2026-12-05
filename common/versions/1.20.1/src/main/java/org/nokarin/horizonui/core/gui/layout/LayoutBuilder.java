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

    public WidgetBuilder addWidget(AbstractWidget widget) {
        return new WidgetBuilder(this, widget);
    }

    public LayoutBuilder padding(Spacing padding) {
        this.containerPadding = padding;
        return this;
    }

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
        int availableWidth = screenWidth - containerPadding.getHorizontal();
        int availableHeight = screenHeight - containerPadding.getVertical();

        int width = config.width != null
                ? config.width.resolve(availableWidth - config.margin.getHorizontal(), config.widget.getWidth(), true)
                : config.widget.getWidth();

        int height = config.height != null
                ? config.height.resolve(availableHeight - config.margin.getVertical(), config.widget.getHeight(), false)
                : config.widget.getHeight();

        if (config.width != null || config.height != null) {
            config.widget.setWidth(width);
//            config.widget.setHeight(height);
        }

        int x = containerPadding.getLeft() + config.margin.getLeft();
        if (config.x != null) {
            int resolvedX = config.x.resolve(availableWidth, width, true);
            x = resolvedX + config.margin.getLeft();
        }

        x = applyHorizontalAlignment(x, width, availableWidth, config.horizontalAlign, config.margin);

        int y = containerPadding.getTop() + config.margin.getTop();
        if (config.y != null) {
            int resolvedY = config.y.resolve(availableHeight, height, false);
            y = resolvedY + config.margin.getTop();
        }

        y = applyVerticalAlignment(y, height, availableHeight, config.verticalAlign, config.margin);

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
