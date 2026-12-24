package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import model.Drawing;
import model.event.DrawingEvent;
import model.event.ShapeAdded;
import model.event.ShapesMoved;
import model.event.StylesChanged;
import model.geom.Point;
import model.geom.Rect;
import model.geom.RgbaColor;
import model.geom.Size;
import model.shapes.Line;
import model.shapes.Rectangle;
import model.shapes.Shape;

class DrawingTest {

    @Test void insertOrderAndHitTest() {
        Drawing d = new Drawing(new Size(100, 100));
        Rectangle bottom = Rectangle.between(new Point(10, 10), new Point(30, 30));
        Line top = new Line(new Point(0, 0), new Point(40, 40));
        d.insert(bottom);
        d.insert(top);
        assertSame(top, d.shapeAt(new Point(20, 20)));
        d.remove(top);
        assertSame(bottom, d.shapeAt(new Point(20, 20)));
        assertNull(d.shapeAt(new Point(90, 90)));
        List<Shape> iterated = new ArrayList<>();
        for (Shape s : d) iterated.add(s);
        assertEquals(Collections.singletonList(bottom), iterated);
    }

    @Test void eventsAreDiffs() {
        Drawing d = new Drawing(new Size(100, 100));
        List<DrawingEvent> events = new ArrayList<>();
        d.addListener(events::add);
        Rectangle r = Rectangle.between(new Point(0, 0), new Point(10, 10));
        d.insert(r);
        d.moveShapes(Collections.singletonList(r), 5, 5);
        d.setStyles(Collections.singletonMap(r, r.style().withColor(new RgbaColor(0xFF00FF00))));
        assertEquals(3, events.size());
        assertTrue(events.get(0) instanceof ShapeAdded);
        ShapesMoved moved = (ShapesMoved) events.get(1);
        assertEquals(5, moved.dx());
        assertEquals(5, moved.dy());
        assertEquals(new Rect(0, 0, 15, 15), moved.affectedBounds());
        StylesChanged styles = (StylesChanged) events.get(2);
        assertEquals(RgbaColor.BLACK, styles.changes().get(r).before().color());
        assertEquals(3, d.revision());
    }

    @Test void iteratorIsReadOnly() {
        Drawing d = new Drawing(new Size(10, 10));
        d.insert(Rectangle.between(new Point(0, 0), new Point(5, 5)));
        assertThrows(UnsupportedOperationException.class, () -> d.iterator().remove());
    }
}
