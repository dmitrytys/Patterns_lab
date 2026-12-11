package model.geom;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public final class Point {
    public static final Point ORIGIN = new Point(0, 0);

    private final int x;
    private final int y;

    public Point(int x, int y) { this.x = x; this.y = y; }

    public int x() { return x; }
    public int y() { return y; }

    public Point translate(int dx, int dy) { return new Point(x + dx, y + dy); }

    public double distanceTo(Point other) { return Math.hypot(x - other.x, y - other.y); }

    public String format() { return x + "," + y; }

    public static Point parse(String s) {
        Objects.requireNonNull(s, "missing point");
        String[] parts = s.split(",");
        if (parts.length != 2) throw new IllegalArgumentException("Bad point: \"" + s + "\"");
        return new Point(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
    }

    public static String formatList(List<Point> points) {
        StringBuilder sb = new StringBuilder();
        for (Point p : points) {
            if (sb.length() > 0) sb.append(';');
            sb.append(p.format());
        }
        return sb.toString();
    }

    public static List<Point> parseList(String s) {
        Objects.requireNonNull(s, "missing points");
        List<Point> out = new ArrayList<>();
        for (String part : s.split(";")) out.add(parse(part));
        return out;
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point)) return false;
        Point p = (Point) o;
        return x == p.x && y == p.y;
    }
    @Override public int hashCode() { return Objects.hash(x, y); }
    @Override public String toString() { return format(); }
}