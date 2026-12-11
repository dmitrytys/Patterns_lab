package model.event;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import model.Drawing;
import model.geom.Rect;
import model.shapes.Shape;

public final class StylesChanged extends DrawingEvent {
    private final Map<Shape, StyleChange> changes;

    public StylesChanged(Drawing source, Map<Shape, StyleChange> changes) {
        super(source);
        this.changes = Collections.unmodifiableMap(new LinkedHashMap<>(changes));
    }

    public Map<Shape, StyleChange> changes() { return changes; }

    @Override public Rect affectedBounds() {
        Rect acc = null;
        for (Shape s : changes.keySet()) {
            Rect b = s.bounds();
            acc = acc == null ? b : acc.union(b);
        }
        return acc;
    }
}