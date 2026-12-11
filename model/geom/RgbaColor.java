package model.geom;

import java.util.Objects;


public final class RgbaColor {
    public static final RgbaColor BLACK = new RgbaColor(0xFF000000);

    private final int argb;

    public RgbaColor(int argb) { this.argb = argb; }

    public int argb() { return argb; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RgbaColor)) return false;
        return argb == ((RgbaColor) o).argb;
    }
    @Override public int hashCode() { return Objects.hash(argb); }
    @Override public String toString() { return String.format("#%08X", argb); }
}