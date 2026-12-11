package model.command;

import java.util.List;

import model.Drawing;
import model.geom.RgbaColor;
import model.shapes.Shape;
import model.shapes.ShapeStyle;

public final class SetColorCommand extends AbstractStyleCommand {
    private final RgbaColor color;

    public SetColorCommand(Drawing drawing, List<Shape> targets, RgbaColor color) {
        super(drawing, targets);
        this.color = color;
    }

    @Override protected ShapeStyle newStyle(ShapeStyle current) { return current.withColor(color); }
}