package model.geom;

import java.util.Objects;

public final class TextGeometry implements Geometry {
    private final String text;
    private final Point baseline;
    private final int fontSize;
    private final Rect bounds;

    public TextGeometry(String text, Point baseline, int fontSize, Rect bounds) {
        this.text = Objects.requireNonNull(text);
        this.baseline = Objects.requireNonNull(baseline);
        this.fontSize = fontSize;
        this.bounds = Objects.requireNonNull(bounds);
    }

    @Override public void paint(Canvas2D canvas) { canvas.drawText(text, baseline, fontSize); }
    @Override public Rect bounds() { return bounds; }
}