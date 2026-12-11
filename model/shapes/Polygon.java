package model.shapes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import model.geom.Geometry;
import model.geom.PathGeometry;
import model.geom.Point;
import model.geom.Polygons;
import model.geom.Rect;


public final class Polygon extends Shape {
    private List<Point> vertices;

    public Polygon(List<Point> vertices) {
        Objects.requireNonNull(vertices, "missing property 'points'");
        if (vertices.size() < 3) throw new IllegalArgumentException("Polygon needs >= 3 vertices");
        this.vertices = new ArrayList<>(vertices);
    }

    public List<Point> vertices() { return Collections.unmodifiableList(vertices); }

    @Override public String type() { return "polygon"; }
    @Override public boolean supportsFill() { return true; }
    @Override public Geometry geometry() { return new PathGeometry(vertices, true, style().isFilled()); }
    @Override public Rect bounds() { return Polygons.bounds(vertices); }

    @Override public void move(int dx, int dy) {
        List<Point> moved = new ArrayList<>(vertices.size());
        for (Point v : vertices) moved.add(v.translate(dx, dy));
        vertices = moved;
    }

    @Override public boolean contains(Point p) { return Polygons.contains(vertices, p, HIT_TOLERANCE); }

    @Override protected void writeGeometry(Map<String, String> props) {
        props.put("points", Point.formatList(vertices));
    }
}