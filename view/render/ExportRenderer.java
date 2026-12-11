package view.render;

import model.geom.Canvas2D;
import model.shapes.Shape;


public final class ExportRenderer extends AbstractDrawingRenderer {
    @Override protected void decorateSelected(Shape s, Canvas2D canvas) { }
    @Override protected void paintPreview(RenderOverlay overlay, Canvas2D canvas) { }
}