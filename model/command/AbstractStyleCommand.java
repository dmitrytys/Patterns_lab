package model.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Drawing;
import model.shapes.Shape;
import model.shapes.ShapeStyle;


public abstract class AbstractStyleCommand implements Command {
    private final Drawing drawing;
    private final List<Shape> targets;
    private Map<Shape, ShapeStyle> before = Collections.emptyMap();

    protected AbstractStyleCommand(Drawing drawing, List<Shape> targets) {
        this.drawing = drawing;
        this.targets = new ArrayList<>(targets);
    }

    @Override public final void execute() {
        before = new LinkedHashMap<>();
        Map<Shape, ShapeStyle> updates = new LinkedHashMap<>();
        for (Shape s : targets) {
            if (!appliesTo(s)) continue;
            before.put(s, s.style());
            updates.put(s, newStyle(s.style()));
        }
        drawing.setStyles(updates);
    }

    @Override public final void undo() { drawing.setStyles(before); }

    protected boolean appliesTo(Shape s) { return true; }

    protected abstract ShapeStyle newStyle(ShapeStyle current);
}