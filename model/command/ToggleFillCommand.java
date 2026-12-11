package model.command;

import java.util.List;

import model.Drawing;
import model.shapes.Shape;
import model.shapes.ShapeStyle;

public final class ToggleFillCommand extends AbstractStyleCommand {
    public ToggleFillCommand(Drawing drawing, List<Shape> targets) { super(drawing, targets); }

    @Override protected boolean appliesTo(Shape s) { return s.supportsFill(); }

    @Override protected ShapeStyle newStyle(ShapeStyle current) {
        return current.withFilled(!current.isFilled());
    }
}