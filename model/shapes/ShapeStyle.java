package model.shapes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import model.geom.RgbaColor;


public final class ShapeStyle {
    public static final ShapeStyle DEFAULT = new ShapeStyle(RgbaColor.BLACK, false, 2f);

    private final RgbaColor color;
    private final boolean filled;
    private final float strokeWidth;

    public ShapeStyle(RgbaColor color, boolean filled, float strokeWidth) {
        this.color = Objects.requireNonNull(color, "color");
        if (strokeWidth <= 0) throw new IllegalArgumentException("Bad stroke width: " + strokeWidth);
        this.filled = filled;
        this.strokeWidth = strokeWidth;
    }

    public RgbaColor color() { return color; }
    public boolean isFilled() { return filled; }
    public float strokeWidth() { return strokeWidth; }

    public ShapeStyle withColor(RgbaColor c) { return new ShapeStyle(c, filled, strokeWidth); }
    public ShapeStyle withFilled(boolean f) { return new ShapeStyle(color, f, strokeWidth); }
    public ShapeStyle withStrokeWidth(float w) { return new ShapeStyle(color, filled, w); }

    public Map<String, String> toProps() {
        Map<String, String> props = new LinkedHashMap<>();
        props.put("color", Integer.toString(color.argb()));
        props.put("filled", filled ? "1" : "0");
        props.put("stroke", Float.toString(strokeWidth));
        return props;
    }

    public static ShapeStyle fromProps(Map<String, String> props) {
        return new ShapeStyle(
            new RgbaColor(Integer.parseInt(props.get("color"))),
            "1".equals(props.get("filled")),
            Float.parseFloat(props.get("stroke")));
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ShapeStyle)) return false;
        ShapeStyle s = (ShapeStyle) o;
        return filled == s.filled && Float.compare(strokeWidth, s.strokeWidth) == 0
            && color.equals(s.color);
    }
    @Override public int hashCode() { return Objects.hash(color, filled, strokeWidth); }
}