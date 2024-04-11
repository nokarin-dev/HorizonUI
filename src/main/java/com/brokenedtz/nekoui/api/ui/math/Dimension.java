package com.brokenedtz.nekoui.api.ui.math;

import org.jetbrains.annotations.NotNull;

public class Dimension {
    public int width;
    public int height;

    public Dimension() {
        this(0, 0);
    }

    public Dimension(Dimension d) {
        this(d.width, d.height);
    }

    public Dimension(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public void setSize(double width, double height) {
        this.width = (int)Math.ceil(width);
        this.height = (int)Math.ceil(height);
    }

    public @NotNull Dimension getSize() {
        return new Dimension(this.width, this.height);
    }

    public void setSize(@NotNull Dimension d) {
        this.setSize(d.width, d.height);
    }

    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public @NotNull Dimension copy() {
        return this.getSize();
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof Dimension d)) {
            return false;
        } else {
            return this.width == d.width && this.height == d.height;
        }
    }

    public int hashCode() {
        int result = 1;
        result = 31 * result + this.width;
        result = 31 * result + this.height;
        return result;
    }

    public String toString() {
        String var10000 = this.getClass().getName();
        return var10000 + "[width=" + this.width + ",height=" + this.height + "]";
    }
}
