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


public final class Freehand extends Shape {
    private List<Point> points;

    public Freehand(List<Point> points) {
        Objects.requireNonNull(points, "missing property 'points'");
        if (points.size() < 2) throw new IllegalArgumentException("Freehand needs >= 2 points");
        this.points = new ArrayList<>(points);
    }

    public List<Point> points() { return Collections.unmodifiableList(points); }

    @Override public String type() { return "freehand"; }
    @Override public Geometry geometry() { return new PathGeometry(points, false, false); }
    @Override public Rect bounds() { return Polygons.bounds(points); }

    @Override public void move(int dx, int dy) {
        List<Point> moved = new ArrayList<>(points.size());
        for (Point p : points) moved.add(p.translate(dx, dy));
        points = moved;
    }

    @Override public boolean contains(Point p) {
        if (!bounds().contains(p, HIT_TOLERANCE)) return false;
        for (int i = 1; i < points.size(); i++) {
            if (Polygons.distanceToSegment(points.get(i - 1), points.get(i), p) <= HIT_TOLERANCE)
                return true;
        }
        return false;
    }

    @Override protected void writeGeometry(Map<String, String> props) {
        props.put("points", Point.formatList(points));
    }
}