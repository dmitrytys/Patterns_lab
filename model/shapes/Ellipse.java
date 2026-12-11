package model.shapes;

import java.util.Map;
import java.util.Objects;

import model.geom.Geometry;
import model.geom.OvalGeometry;
import model.geom.Point;
import model.geom.Rect;

public final class Ellipse extends Shape {
    private Rect rect;

    public Ellipse(Rect rect) { this.rect = Objects.requireNonNull(rect, "missing property 'bounds'"); }

    public static Ellipse between(Point a, Point b) { return new Ellipse(Rect.between(a, b)); }

    @Override public String type() { return "ellipse"; }
    @Override public boolean supportsFill() { return true; }
    @Override public Geometry geometry() { return new OvalGeometry(rect, style().isFilled()); }
    @Override public Rect bounds() { return rect; }
    @Override public void move(int dx, int dy) { rect = rect.translated(dx, dy); }

    @Override public boolean contains(Point p) {
        double rx = rect.width() / 2.0, ry = rect.height() / 2.0;
        if (rx <= 0 || ry <= 0) return rect.contains(p, HIT_TOLERANCE);
        double cx = rect.x() + rx, cy = rect.y() + ry;
        double nx = (p.x() - cx) / (rx + HIT_TOLERANCE);
        double ny = (p.y() - cy) / (ry + HIT_TOLERANCE);
        return nx * nx + ny * ny <= 1.0;
    }

    @Override protected void writeGeometry(Map<String, String> props) {
        props.put("bounds", rect.format());
    }
}