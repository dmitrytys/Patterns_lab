package model.geom;

import java.util.Objects;

public final class OvalGeometry implements Geometry {
    private final Rect bounds;
    private final boolean filled;

    public OvalGeometry(Rect bounds, boolean filled) {
        this.bounds = Objects.requireNonNull(bounds);
        this.filled = filled;
    }

    @Override public void paint(Canvas2D canvas) { canvas.drawOval(bounds, filled); }
    @Override public Rect bounds() { return bounds; }
}