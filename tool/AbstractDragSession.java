package tool;

import java.util.Objects;

import model.geom.Geometry;
import model.geom.Point;
import model.shapes.Shape;


public abstract class AbstractDragSession implements ToolSession {
    private Point anchor;
    private Point current;
    private boolean released;

    @Override public final void press(Point p) {
        anchor = Objects.requireNonNull(p);
        current = p;
        released = false;
    }

    @Override public final void drag(Point p) { if (anchor != null) current = p; }

    @Override public final void release(Point p) {
        if (anchor != null) { current = p; released = true; }
    }

    @Override public final void cancel() { anchor = null; current = null; released = false; }

    @Override public final Geometry preview() {
        return anchor == null ? null : buildShape(anchor, current).geometry();
    }

    @Override public final Shape result() {
        return released && !anchor.equals(current) ? buildShape(anchor, current) : null;
    }

    protected abstract Shape buildShape(Point anchor, Point current);
}