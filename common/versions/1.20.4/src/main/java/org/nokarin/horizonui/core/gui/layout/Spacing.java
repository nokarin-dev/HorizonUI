/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.layout;

public class Spacing {
    private final int top;
    private final int right;
    private final int bottom;
    private final int left;

    private Spacing(int top, int right, int bottom, int left) {
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.left = left;
    }

    public static Spacing all(int value) {
        return new Spacing(value, value, value, value);
    }

    public static Spacing symmetric(int vertical, int horizontal) {
        return new Spacing(vertical, horizontal, vertical, horizontal);
    }

    public static Spacing only(int top, int right, int bottom, int left) {
        return new Spacing(top, right, bottom, left);
    }

    public static Spacing horizontal(int value) {
        return new Spacing(0, value, 0, value);
    }

    public static Spacing vertical(int value) {
        return new Spacing(value, 0, value, 0);
    }

    public static Spacing none() {
        return new Spacing(0, 0, 0, 0);
    }

    public int getTop() {
        return top;
    }

    public int getRight() {
        return right;
    }

    public int getBottom() {
        return bottom;
    }

    public int getLeft() {
        return left;
    }

    public int getHorizontal() {
        return left + right;
    }

    public int getVertical() {
        return top + bottom;
    }
}
