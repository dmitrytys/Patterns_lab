package view.render;

import java.util.Objects;

import model.Selection;
import model.geom.Geometry;
import model.geom.Point;
import model.shapes.ShapeStyle;


public final class RenderOverlay {
    private final Selection selection;
    private final Geometry preview;
    private final ShapeStyle previewStyle;
    private final Point moveDelta;

    public RenderOverlay(Selection selection, Geometry preview, ShapeStyle previewStyle, Point moveDelta) {
        this.selection = Objects.requireNonNull(selection);
        this.preview = preview;
        this.previewStyle = previewStyle;
        this.moveDelta = Objects.requireNonNull(moveDelta);
    }

    public static RenderOverlay empty() {
        return new RenderOverlay(new Selection(), null, null, Point.ORIGIN);
    }

    public Selection selection() { return selection; }
    public Geometry preview() { return preview; }
    public ShapeStyle previewStyle() { return previewStyle; }
    public Point moveDelta() { return moveDelta; }
}