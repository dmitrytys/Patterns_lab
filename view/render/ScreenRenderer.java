package view.render;

import java.util.Arrays;

import model.geom.Canvas2D;
import model.geom.Point;
import model.geom.Rect;
import model.geom.RgbaColor;
import model.shapes.Shape;


public final class ScreenRenderer extends AbstractDrawingRenderer {
    private static final RgbaColor SELECTION_COLOR = new RgbaColor(0xFFFF00FF);
    private static final float SELECTION_STROKE = 1f;
    private static final int CORNER_LENGTH = 10;
    private static final int CORNER_OFFSET = 5;

    @Override protected void decorateSelected(Shape s, Canvas2D canvas) {
        Rect b = s.bounds().expanded(CORNER_OFFSET);
        canvas.setColor(SELECTION_COLOR);
        canvas.setStrokeWidth(SELECTION_STROKE);
        int x1 = b.x(), y1 = b.y(), x2 = b.right(), y2 = b.bottom();
        canvas.drawPath(Arrays.asList(new Point(x1, y1 + CORNER_LENGTH),
            new Point(x1, y1), new Point(x1 + CORNER_LENGTH, y1)), false, false);
        canvas.drawPath(Arrays.asList(new Point(x2 - CORNER_LENGTH, y2),
            new Point(x2, y2), new Point(x2, y2 - CORNER_LENGTH)), false, false);
        canvas.drawPath(Arrays.asList(new Point(x2 - CORNER_LENGTH, y1),
            new Point(x2, y1), new Point(x2, y1 + CORNER_LENGTH)), false, false);
        canvas.drawPath(Arrays.asList(new Point(x1, y2 - CORNER_LENGTH),
            new Point(x1, y2), new Point(x1 + CORNER_LENGTH, y2)), false, false);
    }
}