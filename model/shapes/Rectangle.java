package model.shapes;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import model.geom.Geometry;
import model.geom.PathGeometry;
import model.geom.Point;
import model.geom.Rect;

public final class Rectangle extends Shape {
    private Rect rect;

    public Rectangle(Rect rect) { this.rect = Objects.requireNonNull(rect, "missing property 'bounds'"); }

    public static Rectangle between(Point a, Point b) { return new Rectangle(Rect.between(a, b)); }

    @Override public String type() { return "rect"; }
    @Override public boolean supportsFill() { return true; }

    @Override public Geometry geometry() {
        List<Point> corners = Arrays.asList(
            new Point(rect.x(), rect.y()),
            new Point(rect.right(), rect.y()),
            new Point(rect.right(), rect.bottom()),
            new Point(rect.x(), rect.bottom()));
        return new PathGeometry(corners, true, style().isFilled());
    }

    @Override public Rect bounds() { return rect; }
    @Override public void move(int dx, int dy) { rect = rect.translated(dx, dy); }

    @Override protected void writeGeometry(Map<String, String> props) {
        props.put("bounds", rect.format());
    }
}