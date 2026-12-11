package model.event;

import model.Drawing;
import model.geom.Rect;
import model.shapes.Shape;

public final class ShapeRemoved extends DrawingEvent {
    private final Shape shape;
    private final int index;

    public ShapeRemoved(Drawing source, Shape shape, int index) {
        super(source);
        this.shape = shape;
        this.index = index;
    }

    public Shape shape() { return shape; }
    public int index() { return index; }

    @Override public Rect affectedBounds() { return shape.bounds(); }
}