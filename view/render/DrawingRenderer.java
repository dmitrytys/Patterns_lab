package view.render;

import model.Drawing;
import model.geom.Canvas2D;

public interface DrawingRenderer {
    void render(Drawing drawing, RenderOverlay overlay, Canvas2D canvas);
}