/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.slider;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class ConfigSlider extends AbstractSliderButton {
    private final int min;
    private final int max;
    private final Consumer<Integer> onChange;

    public ConfigSlider(int x, int y, int width, int height, int min, int max, int currentValue, Consumer<Integer> onChange) {
        super(x, y, width, height, Component.literal("Frame: " + currentValue), (currentValue - min) / (float) (max - min));
        this.min = min;
        this.max = max;
        this.onChange = onChange;
    }

    @Override
    protected void updateMessage() {
        this.setMessage(Component.literal("Frame: " + getIntValue()));
    }

    @Override
    protected void applyValue() {
        int value = getIntValue();
        onChange.accept(value);
    }

    private int getIntValue() {
        return min + (int) ((max - min) * this.value);
    }
}
