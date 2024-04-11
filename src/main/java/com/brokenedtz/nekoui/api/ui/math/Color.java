package com.brokenedtz.nekoui.api.ui.math;

import org.jetbrains.annotations.NotNull;

public final class Color {
    private final int color;
    private final float h;
    private final float s;
    private final float b;

    private Color(int color) {
        this.color = color;
        float[] hsb = java.awt.Color.RGBtoHSB(this.getRed(), this.getGreen(), this.getBlue(), new float[3]);
        this.h = hsb[0];
        this.s = hsb[1];
        this.b = hsb[2];
    }

    public static @NotNull Color ofTransparent(int color) {
        return new Color(color);
    }

    public static @NotNull Color ofOpaque(int color) {
        return new Color(-16777216 | color);
    }

    public static @NotNull Color ofRGB(float r, float g, float b) {
        return ofRGBA(r, g, b, 1.0F);
    }

    public static @NotNull Color ofRGB(int r, int g, int b) {
        return ofRGBA(r, g, b, 255);
    }

    public static @NotNull Color ofRGBA(float r, float g, float b, float a) {
        return ofRGBA((int)((double)(r * 255.0F) + 0.5), (int)((double)(g * 255.0F) + 0.5), (int)((double)(b * 255.0F) + 0.5), (int)((double)(a * 255.0F) + 0.5));
    }

    public static @NotNull Color ofRGBA(int r, int g, int b, int a) {
        return new Color((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255);
    }

    public static @NotNull Color ofHSB(float h, float s, float b) {
        return ofOpaque(java.awt.Color.HSBtoRGB(h, s, b));
    }

    public static @NotNull Color ofHSBA(float h, float s, float b, int a) {
        return ofTransparent(java.awt.Color.HSBtoRGB(h, s, b) & 16777215 | a << 24);
    }

    public int getColor() {
        return this.color;
    }

    public int getOpaque() {
        return this.color | -16777216;
    }

    public int getRGB() {
        return this.color & 16777215;
    }

    public int getAlpha() {
        return this.color >> 24 & 255;
    }

    public int getRed() {
        return this.color >> 16 & 255;
    }

    public int getGreen() {
        return this.color >> 8 & 255;
    }

    public int getBlue() {
        return this.color & 255;
    }

    public @NotNull Color brighter(double factor) {
        int r = this.getRed();
        int g = this.getGreen();
        int b = this.getBlue();
        int i = (int)(1.0 / (1.0 - 1.0 / factor));
        if (r == 0 && g == 0 && b == 0) {
            return ofRGBA(i, i, i, this.getAlpha());
        } else {
            if (r > 0 && r < i) {
                r = i;
            }

            if (g > 0 && g < i) {
                g = i;
            }

            if (b > 0 && b < i) {
                b = i;
            }

            return ofRGBA(Math.min((int)((double)r / (1.0 / factor)), 255), Math.min((int)((double)g / (1.0 / factor)), 255), Math.min((int)((double)b / (1.0 / factor)), 255), this.getAlpha());
        }
    }

    public @NotNull Color darker(double factor) {
        return ofRGBA(Math.max((int)((double)this.getRed() * (1.0 / factor)), 0), Math.max((int)((double)this.getGreen() * (1.0 / factor)), 0), Math.max((int)((double)this.getBlue() * (1.0 / factor)), 0), this.getAlpha());
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (other != null && this.getClass() == other.getClass()) {
            return this.color == ((Color)other).color;
        } else {
            return false;
        }
    }

    public int hashCode() {
        return this.color;
    }

    public String toString() {
        int var10000 = this.getRed();
        return "Color{r=" + var10000 + "g=" + this.getGreen() + "b=" + this.getBlue() + "}";
    }

    public float getHue() {
        return this.h;
    }

    public float getSaturation() {
        return this.s;
    }

    public float getBrightness() {
        return this.b;
    }
}
