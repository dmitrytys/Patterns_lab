package model.geom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class PathGeometry implements Geometry {
    private final List<Point> points;
    private final boolean closed;
    private final boolean filled;

    public PathGeometry(List<Point> points, boolean closed, boolean filled) {
        Objects.requireNonNull(points, "points");
        if (points.isEmpty()) throw new IllegalArgumentException("Empty path");
        this.points = Collections.unmodifiableList(new ArrayList<>(points));
        this.closed = closed;
        this.filled = filled;
    }

    public List<Point> points() { return points; }
    public boolean isClosed() { return closed; }
    public boolean isFilled() { return filled; }

    @Override public void paint(Canvas2D canvas) { canvas.drawPath(points, closed, filled); }
    @Override public Rect bounds() { return Polygons.bounds(points); }
}