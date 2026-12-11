package model.shapes;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

import model.geom.Geometry;
import model.geom.PathGeometry;
import model.geom.Point;
import model.geom.Polygons;
import model.geom.Rect;

public final class Line extends Shape {
    private Point a;
    private Point b;

    public Line(Point a, Point b) {
        this.a = Objects.requireNonNull(a, "missing property 'a'");
        this.b = Objects.requireNonNull(b, "missing property 'b'");
    }

    public Point a() { return a; }
    public Point b() { return b; }

    @Override public String type() { return "line"; }
    @Override public Geometry geometry() { return new PathGeometry(Arrays.asList(a, b), false, false); }
    @Override public Rect bounds() { return Rect.between(a, b); }

    @Override public void move(int dx, int dy) {
        a = a.translate(dx, dy);
        b = b.translate(dx, dy);
    }

    @Override public boolean contains(Point p) {
        return Polygons.distanceToSegment(a, b, p) <= HIT_TOLERANCE;
    }

    @Override protected void writeGeometry(Map<String, String> props) {
        props.put("a", a.format());
        props.put("b", b.format());
    }
}