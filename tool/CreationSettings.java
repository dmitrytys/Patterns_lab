package tool;

import java.util.Objects;

import model.geom.RgbaColor;
import model.shapes.ShapeStyle;


public final class CreationSettings {
    public static final CreationSettings DEFAULT =
        new CreationSettings(RgbaColor.BLACK, false, 12, null);

    private final RgbaColor color;
    private final boolean filled;
    private final int fontSize;
    private final String text;

    public CreationSettings(RgbaColor color, boolean filled, int fontSize, String text) {
        this.color = Objects.requireNonNull(color);
        this.filled = filled;
        this.fontSize = fontSize;
        this.text = text;
    }

    public RgbaColor color() { return color; }
    public boolean isFilled() { return filled; }
    public int fontSize() { return fontSize; }
    public String text() { return text; }

    public CreationSettings withText(String text) {
        return new CreationSettings(color, filled, fontSize, text);
    }

    public ShapeStyle style() {
        return new ShapeStyle(color, filled, ShapeStyle.DEFAULT.strokeWidth());
    }
}