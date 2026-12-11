package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import model.event.DrawingEvent;
import model.event.ShapeAdded;
import model.event.ShapeRemoved;
import model.event.ShapesMoved;
import model.event.StyleChange;
import model.event.StylesChanged;
import model.geom.Point;
import model.geom.Size;
import model.shapes.Shape;
import model.shapes.ShapeStyle;


public final class Drawing implements Iterable<Shape> {
    private final List<Shape> shapes = new ArrayList<>();
    private final List<DrawingListener> listeners = new ArrayList<>();
    private final Size size;
    private long revision;

    public Drawing(Size size) { this.size = Objects.requireNonNull(size, "size"); }

    public Size size() { return size; }
    public long revision() { return revision; }
    public int shapeCount() { return shapes.size(); }
    public List<Shape> shapes() { return Collections.unmodifiableList(shapes); }
    public int indexOf(Shape s) { return shapes.indexOf(s); }

    
    @Override public Iterator<Shape> iterator() { return shapes().iterator(); }

   
    public Shape shapeAt(Point p) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(p)) return shapes.get(i);
        }
        return null;
    }

    public void addListener(DrawingListener l) { if (!listeners.contains(l)) listeners.add(l); }
    public void removeListener(DrawingListener l) { listeners.remove(l); }

    public void insert(Shape s) { insert(shapes.size(), s); }

    public void insert(int index, Shape s) {
        Objects.requireNonNull(s, "shape");
        if (index < 0 || index > shapes.size()) throw new IndexOutOfBoundsException("index " + index);
        shapes.add(index, s);
        publish(new ShapeAdded(this, s, index));
    }

    public void remove(Shape s) {
        int i = shapes.indexOf(s);
        if (i < 0) return;
        shapes.remove(i);
        publish(new ShapeRemoved(this, s, i));
    }

    public void moveShapes(List<Shape> targets, int dx, int dy) {
        if (dx == 0 && dy == 0) return;
        List<Shape> affected = new ArrayList<>();
        for (Shape s : targets) if (shapes.contains(s)) affected.add(s);
        if (affected.isEmpty()) return;
        for (Shape s : affected) s.move(dx, dy);
        publish(new ShapesMoved(this, affected, dx, dy));
    }

    public void setStyles(Map<Shape, ShapeStyle> updates) {
        Map<Shape, StyleChange> changes = new LinkedHashMap<>();
        for (Map.Entry<Shape, ShapeStyle> e : updates.entrySet()) {
            Shape s = e.getKey();
            if (!shapes.contains(s)) continue;
            ShapeStyle before = s.style();
            ShapeStyle after = Objects.requireNonNull(e.getValue(), "style");
            if (before.equals(after)) continue;
            s.setStyle(after);
            changes.put(s, new StyleChange(before, after));
        }
        if (!changes.isEmpty()) publish(new StylesChanged(this, changes));
    }

    private void publish(DrawingEvent event) {
        revision++;
        for (DrawingListener l : new ArrayList<>(listeners)) l.onDrawingEvent(event);
    }
}