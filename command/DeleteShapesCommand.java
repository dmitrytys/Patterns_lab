package model.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

import model.Drawing;
import model.shapes.Shape;


public final class DeleteShapesCommand implements Command {
    private final Drawing drawing;
    private final List<Shape> targets;
    private final NavigableMap<Integer, Shape> removed = new TreeMap<>();

    public DeleteShapesCommand(Drawing drawing, List<Shape> targets) {
        this.drawing = drawing;
        this.targets = new ArrayList<>(targets);
    }

    @Override public void execute() {
        removed.clear();
        for (Shape s : targets) {
            int i = drawing.indexOf(s);
            if (i >= 0) removed.put(i, s);
        }
        for (Shape s : removed.values()) drawing.remove(s);
    }

    @Override public void undo() {
        for (Map.Entry<Integer, Shape> e : removed.entrySet()) {
            drawing.insert(e.getKey(), e.getValue());
        }
    }
}