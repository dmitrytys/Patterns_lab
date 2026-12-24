package tests;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import model.Drawing;
import model.Selection;
import model.geom.*;
import model.shapes.Rectangle;
import view.render.*;

class RendererTest {
    private static final class RecordingCanvas implements Canvas2D {
        final List<String> log = new ArrayList<>();
        @Override public void setColor(RgbaColor c) { log.add("color"); }
        @Override public void setStrokeWidth(float w) { log.add("stroke"); }
        @Override public void drawPath(List<Point> p, boolean closed, boolean filled) { log.add("path"); }
        @Override public void drawOval(Rect b, boolean filled) { log.add("oval"); }
        @Override public void drawText(String t, Point b, int s) { log.add("text"); }
        @Override public void save() { log.add("save"); }
        @Override public void translate(int dx, int dy) { log.add("translate " + dx + "," + dy); }
        @Override public void restore() { log.add("restore"); }
    }

    @Test void screenDrawsSelectionCornersExportDoesNot() {
        Drawing d = new Drawing(new Size(100, 100));
        Rectangle r = Rectangle.between(new Point(0, 0), new Point(10, 10));
        d.insert(r);
        Selection sel = new Selection(); sel.add(r);
        RenderOverlay ov = new RenderOverlay(sel, null, null, Point.ORIGIN);

        RecordingCanvas screen = new RecordingCanvas();
        new ScreenRenderer().render(d, ov, screen);
        assertEquals(5, screen.log.stream().filter("path"::equals).count()); // фигура + 4 угла

        RecordingCanvas export = new RecordingCanvas();
        new ExportRenderer().render(d, ov, export);
        assertEquals(1, export.log.stream().filter("path"::equals).count());
    }

    @Test void dragPreviewShiftsSelectedWithoutTouchingModel() {
        Drawing d = new Drawing(new Size(100, 100));
        Rectangle a = Rectangle.between(new Point(0, 0), new Point(5, 5));
        d.insert(a);
        d.insert(Rectangle.between(new Point(20, 20), new Point(25, 25)));
        Selection sel = new Selection(); sel.add(a);

        RecordingCanvas c = new RecordingCanvas();
        new ScreenRenderer().render(d, new RenderOverlay(sel, null, null, new Point(7, 3)), c);
        assertTrue(c.log.contains("save"));
        assertTrue(c.log.contains("translate 7,3"));
        assertTrue(c.log.contains("restore"));
        assertEquals(new Rect(0, 0, 5, 5), a.bounds()); // модель не изменена
    }
}
