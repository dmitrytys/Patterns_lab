package model.geom;

import java.util.Objects;


public final class Rect {
    private final int x, y, width, height;

    public Rect(int x, int y, int width, int height) {
        if (width < 0 || height < 0)
            throw new IllegalArgumentException("Negative size: " + width + "x" + height);
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public static Rect between(Point a, Point b) {
        int x1 = Math.min(a.x(), b.x()), y1 = Math.min(a.y(), b.y());
        int x2 = Math.max(a.x(), b.x()), y2 = Math.max(a.y(), b.y());
        return new Rect(x1, y1, x2 - x1, y2 - y1);
    }

    public int x() { return x; }
    public int y() { return y; }
    public int width() { return width; }
    public int height() { return height; }
    public int right() { return x + width; }
    public int bottom() { return y + height; }

    public boolean contains(Point p, int tolerance) {
        return p.x() >= x - tolerance && p.x() <= right() + tolerance
            && p.y() >= y - tolerance && p.y() <= bottom() + tolerance;
    }

    public Rect translated(int dx, int dy) { return new Rect(x + dx, y + dy, width, height); }

    public Rect expanded(int margin) {
        return new Rect(x - margin, y - margin, width + 2 * margin, height + 2 * margin);
    }

    public Rect union(Rect o) {
        int nx = Math.min(x, o.x), ny = Math.min(y, o.y);
        int nr = Math.max(right(), o.right()), nb = Math.max(bottom(), o.bottom());
        return new Rect(nx, ny, nr - nx, nb - ny);
    }

    public String format() { return x + "," + y + "," + width + "," + height; }

    public static Rect parse(String s) {
        Objects.requireNonNull(s, "missing rect");
        String[] p = s.split(",");
        if (p.length != 4) throw new IllegalArgumentException("Bad rect: \"" + s + "\"");
        return new Rect(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()),
                        Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim()));
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rect)) return false;
        Rect r = (Rect) o;
        return x == r.x && y == r.y && width == r.width && height == r.height;
    }
    @Override public int hashCode() { return Objects.hash(x, y, width, height); }
    @Override public String toString() { return format(); }
}