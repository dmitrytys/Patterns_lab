package model.geom;

import java.util.Objects;


public final class Size {
    private final int width;
    private final int height;

    public Size(int width, int height) {
        if (width <= 0 || height <= 0)
            throw new IllegalArgumentException("Size must be positive: " + width + "x" + height);
        this.width = width;
        this.height = height;
    }

    public int width() { return width; }
    public int height() { return height; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Size)) return false;
        Size s = (Size) o;
        return width == s.width && height == s.height;
    }
    @Override public int hashCode() { return Objects.hash(width, height); }
    @Override public String toString() { return width + "x" + height; }
}