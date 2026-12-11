package model.event;

import model.shapes.ShapeStyle;


public final class StyleChange {
    private final ShapeStyle before;
    private final ShapeStyle after;

    public StyleChange(ShapeStyle before, ShapeStyle after) {
        this.before = before;
        this.after = after;
    }

    public ShapeStyle before() { return before; }
    public ShapeStyle after() { return after; }
}