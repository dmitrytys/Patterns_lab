package model.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.Drawing;
import model.geom.Rect;
import model.shapes.Shape;

public final class ShapesMoved extends DrawingEvent {
    private final List<Shape> shapes;
    private final int dx, dy;

    public ShapesMoved(Drawing source, List<Shape> shapes, int dx, int dy) {
        super(source);
        this.shapes = Collections.unmodifiableList(new ArrayList<>(shapes));
        this.dx = dx;
        this.dy = dy;
    }

    public List<Shape> shapes() { return shapes; }
    public int dx() { return dx; }
    public int dy() { return dy; }

    @Override public Rect affectedBounds() {
        Rect acc = null;
        for (Shape s : shapes) {
            Rect now = s.bounds();
            Rect both = now.union(now.translated(-dx, -dy)); // старая + новая позиция
            acc = acc == null ? both : acc.union(both);
        }
        return acc;
    }
}