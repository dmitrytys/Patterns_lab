package model.event;

import model.Drawing;
import model.geom.Rect;

public abstract class DrawingEvent {
    private final Drawing source;

    protected DrawingEvent(Drawing source) { this.source = source; }

    public final Drawing source() { return source; }

   
    public abstract Rect affectedBounds();
}