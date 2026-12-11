package model.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.Selection;
import model.shapes.Shape;


public final class SelectionEvent {
    private final Selection source;
    private final List<Shape> added;
    private final List<Shape> removed;

    public SelectionEvent(Selection source, List<Shape> added, List<Shape> removed) {
        this.source = source;
        this.added = Collections.unmodifiableList(new ArrayList<>(added));
        this.removed = Collections.unmodifiableList(new ArrayList<>(removed));
    }

    public Selection source() { return source; }
    public List<Shape> added() { return added; }
    public List<Shape> removed() { return removed; }
}