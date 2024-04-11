package com.brokenedtz.nekoui.api.ui.math;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class Point implements Cloneable {
    public int x;
    public int y;

    public static @NotNull Point of(int x, int y) {
        return new Point(x, y);
    }

    public static @NotNull Point of(double x, double y) {
        return new Point((int)x, (int)y);
    }

    public static @NotNull Point origin() {
        return new Point(0, 0);
    }

    private Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public @NotNull Point getPos() {
        return of(this.x, this.y);
    }

    public @NotNull Point clone() {
        return this.getPos();
    }

    public void setPos(double x, double y) {
        this.x = (int)Math.floor(x + 0.5);
        this.y = (int)Math.floor(y + 0.5);
    }

    public void move(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void translate(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof Point pt)) {
            return super.equals(obj);
        } else {
            return this.x == pt.x && this.y == pt.y;
        }
    }

    public int hashCode() {
        int result = 1;
        result = 31 * result + this.x;
        result = 31 * result + this.y;
        return result;
    }

    public String toString() {
        String var10000 = this.getClass().getName();
        return var10000 + "[x=" + this.x + ",y=" + this.y + "]";
    }

    public float distance(float x, float y) {
        float dx = x - (float)this.getX();
        float dy = y - (float)this.getY();
        return Mth.abs(dx * dx + dy * dy);
    }

    public double distance(double x, double y) {
        double dx = x - (double)this.getX();
        double dy = y - (double)this.getY();
        return (double)Mth.abs((float)(dx * dx + dy * dy));
    }

    public float distance(Point point) {
        return this.distance((float)point.getX(), (float)point.getY());
    }
}
