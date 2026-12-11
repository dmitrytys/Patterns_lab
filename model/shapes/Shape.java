package model.shapes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import model.geom.Geometry;
import model.geom.Point;
import model.geom.Rect;


public abstract class Shape {
    protected static final int HIT_TOLERANCE = 3;

    private ShapeStyle style = ShapeStyle.DEFAULT;

    public final ShapeStyle style() { return style; }

    
    public final void setStyle(ShapeStyle style) {
        this.style = Objects.requireNonNull(style, "style");
    }

    public boolean supportsFill() { return false; }

    public abstract String type();
    public abstract Geometry geometry();
    public abstract Rect bounds();
    public abstract void move(int dx, int dy);

    public boolean contains(Point p) { return bounds().contains(p, HIT_TOLERANCE); }

   
    public final Map<String, String> serialize() {
        Map<String, String> props = new LinkedHashMap<>(style.toProps());
        writeGeometry(props);
        return props;
    }

    protected abstract void writeGeometry(Map<String, String> props);
}