package model.shapes;

import java.util.Map;
import java.util.Objects;

import model.geom.Geometry;
import model.geom.Point;
import model.geom.Rect;
import model.geom.Size;
import model.geom.TextGeometry;
import model.geom.TextMeasurer;

public final class Text extends Shape {
    private Point baseline;
    private final String text;
    private final int fontSize;
    private final Size metrics;
    private final int ascent;

    public Text(Point baseline, String text, int fontSize, TextMeasurer measurer) {
        this.baseline = Objects.requireNonNull(baseline, "missing property 'baseline'");
        Objects.requireNonNull(text, "missing property 'text'");
        if (text.isEmpty()) throw new IllegalArgumentException("Empty text");
        if (fontSize <= 0) throw new IllegalArgumentException("Bad font size: " + fontSize);
        Objects.requireNonNull(measurer, "measurer");
        this.text = text;
        this.fontSize = fontSize;
        this.metrics = measurer.measure(text, fontSize);
        this.ascent = measurer.ascent(fontSize);
    }

    public String text() { return text; }
    public int fontSize() { return fontSize; }

    @Override public String type() { return "text"; }
    @Override public Geometry geometry() { return new TextGeometry(text, baseline, fontSize, bounds()); }

    @Override public Rect bounds() {
        return new Rect(baseline.x(), baseline.y() - ascent, metrics.width(), metrics.height());
    }

    @Override public void move(int dx, int dy) { baseline = baseline.translate(dx, dy); }

    @Override protected void writeGeometry(Map<String, String> props) {
        props.put("baseline", baseline.format());
        props.put("size", Integer.toString(fontSize));
        props.put("text", text); 
    }
}