package model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import model.event.SelectionEvent;
import model.shapes.Shape;


public final class Selection implements Iterable<Shape> {
    private final List<Shape> selected = new ArrayList<>();
    private final List<SelectionListener> listeners = new ArrayList<>();

    public Selection() { }

    public Selection(Collection<Shape> c) {
        for (Shape s : c) if (!selected.contains(s)) selected.add(s);
    }

    public void addListener(SelectionListener l) { if (!listeners.contains(l)) listeners.add(l); }
    public void removeListener(SelectionListener l) { listeners.remove(l); }

    public void add(Shape s) {
        if (!selected.contains(s)) {
            selected.add(s);
            publish(Collections.singletonList(s), Collections.<Shape>emptyList());
        }
    }

    public void addAll(Collection<Shape> c) {
        List<Shape> added = new ArrayList<>();
        for (Shape s : c) {
            if (!selected.contains(s)) { selected.add(s); added.add(s); }
        }
        if (!added.isEmpty()) publish(added, Collections.<Shape>emptyList());
    }

    public void remove(Shape s) {
        if (selected.remove(s)) publish(Collections.<Shape>emptyList(), Collections.singletonList(s));
    }

    public void clear() {
        if (selected.isEmpty()) return;
        List<Shape> removed = new ArrayList<>(selected);
        selected.clear();
        publish(Collections.<Shape>emptyList(), removed);
    }

    public void retainAll(Collection<Shape> keep) {
        List<Shape> removed = new ArrayList<>();
        for (Shape s : selected) if (!keep.contains(s)) removed.add(s);
        if (removed.isEmpty()) return;
        selected.retainAll(keep);
        publish(Collections.<Shape>emptyList(), removed);
    }

    public boolean contains(Shape s) { return selected.contains(s); }
    public boolean isEmpty() { return selected.isEmpty(); }
    public int size() { return selected.size(); }
    public List<Shape> asList() { return new ArrayList<>(selected); }
    public Selection copy() { return new Selection(selected); }

    @Override public Iterator<Shape> iterator() {
        return Collections.unmodifiableList(selected).iterator();
    }

    private void publish(List<Shape> added, List<Shape> removed) {
        SelectionEvent event = new SelectionEvent(this, added, removed);
        for (SelectionListener l : new ArrayList<>(listeners)) l.onSelectionChanged(event);
    }
}