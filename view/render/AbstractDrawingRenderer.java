package view.render;

import model.Drawing;
import model.Selection;
import model.geom.Canvas2D;
import model.geom.Point;
import model.shapes.Shape;


public abstract class AbstractDrawingRenderer implements DrawingRenderer {

    @Override public final void render(Drawing drawing, RenderOverlay overlay, Canvas2D canvas) {
        Selection sel = overlay.selection();
        Point delta = overlay.moveDelta();
        for (Shape s : drawing) {
            boolean shifted = sel.contains(s) && !Point.ORIGIN.equals(delta);
            if (shifted) { canvas.save(); canvas.translate(delta.x(), delta.y()); }
            paintShape(s, canvas);
            if (sel.contains(s)) decorateSelected(s, canvas);
            if (shifted) canvas.restore();
        }
        paintPreview(overlay, canvas);
    }

    protected void paintShape(Shape s, Canvas2D canvas) {
        canvas.setColor(s.style().color());
        canvas.setStrokeWidth(s.style().strokeWidth());
        s.geometry().paint(canvas);
    }

    protected abstract void decorateSelected(Shape s, Canvas2D canvas);

    protected void paintPreview(RenderOverlay overlay, Canvas2D canvas) {
        if (overlay.preview() == null) return;
        canvas.setColor(overlay.previewStyle().color());
        canvas.setStrokeWidth(overlay.previewStyle().strokeWidth());
        overlay.preview().paint(canvas);
    }
}