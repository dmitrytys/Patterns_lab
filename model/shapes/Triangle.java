package model.shapes;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import model.geom.Geometry;
import model.geom.PathGeometry;
import model.geom.Point;
import model.geom.Polygons;
import model.geom.Rect;

public final class Triangle extends Shape {
    private Point p1, p2, p3;

    public Triangle(Point p1, Point p2, Point p3) {
        this.p1 = Objects.requireNonNull(p1, "missing property 'p1'");
        this.p2 = Objects.requireNonNull(p2, "missing property 'p2'");
        this.p3 = Objects.requireNonNull(p3, "missing property 'p3'");
    }

    public static Triangle between(Point a, Point b) {
        int left = Math.min(a.x(), b.x()), right = Math.max(a.x(), b.x());
        int top = Math.min(a.y(), b.y()), bottom = Math.max(a.y(), b.y());
        return new Triangle(new Point((left + right) / 2, top),
                            new Point(left, bottom), new Point(right, bottom));
    }

    private List<Point> vertices() { return Arrays.asList(p1, p2, p3); }

    @Override public String type() { return "triangle"; }
    @Override public boolean supportsFill() { return true; }
    @Override public Geometry geometry() { return new PathGeometry(vertices(), true, style().isFilled()); }
    @Override public Rect bounds() { return Polygons.bounds(vertices()); }

    @Override public void move(int dx, int dy) {
        p1 = p1.translate(dx, dy);
        p2 = p2.translate(dx, dy);
        p3 = p3.translate(dx, dy);
    }

    @Override public boolean contains(Point p) {
        return Polygons.contains(vertices(), p, HIT_TOLERANCE);
    }

    @Override protected void writeGeometry(Map<String, String> props) {
        props.put("p1", p1.format());
        props.put("p2", p2.format());
        props.put("p3", p3.format());
    }
}