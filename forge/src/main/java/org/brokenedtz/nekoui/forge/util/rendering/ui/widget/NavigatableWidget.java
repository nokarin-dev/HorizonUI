package org.brokenedtz.nekoui.forge.util.rendering.ui.widget;

public interface NavigatableWidget {
    boolean isFocusable();

    void setFocusable(boolean focusable);

    boolean isNavigatable();

    void setNavigatable(boolean navigatable);
}
