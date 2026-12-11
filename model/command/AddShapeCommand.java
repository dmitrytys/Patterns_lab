package model.command;

import model.Drawing;
import model.shapes.Shape;

public final class AddShapeCommand implements Command {
    private final Drawing drawing;
    private final Shape shape;

    public AddShapeCommand(Drawing drawing, Shape shape) {
        this.drawing = drawing;
        this.shape = shape;
    }

    @Override public void execute() { drawing.insert(shape); }
    @Override public void undo() { drawing.remove(shape); }
}