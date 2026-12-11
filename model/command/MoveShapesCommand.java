package model.command;

import java.util.ArrayList;
import java.util.List;

import model.Drawing;
import model.shapes.Shape;


public final class MoveShapesCommand implements Command {
    private final Drawing drawing;
    private final List<Shape> targets;
    private final int dx, dy;

    public MoveShapesCommand(Drawing drawing, List<Shape> targets, int dx, int dy) {
        this.drawing = drawing;
        this.targets = new ArrayList<>(targets);
        this.dx = dx;
        this.dy = dy;
    }

    @Override public void execute() { drawing.moveShapes(targets, dx, dy); }
    @Override public void undo() { drawing.moveShapes(targets, -dx, -dy); }
}