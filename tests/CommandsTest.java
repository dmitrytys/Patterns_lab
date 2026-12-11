package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import model.Drawing;
import model.command.AddShapeCommand;
import model.command.DeleteShapesCommand;
import model.command.HistoryManager;
import model.command.MoveShapesCommand;
import model.command.SetColorCommand;
import model.command.ToggleFillCommand;
import model.geom.Point;
import model.geom.Rect;
import model.geom.RgbaColor;
import model.geom.Size;
import model.shapes.Line;
import model.shapes.Rectangle;

class CommandsTest {
    private final Drawing drawing = new Drawing(new Size(200, 200));

    private Rectangle rect(int x1, int y1, int x2, int y2) {
        return Rectangle.between(new Point(x1, y1), new Point(x2, y2));
    }

    @Test void addUndoRedo() {
        HistoryManager h = new HistoryManager();
        Rectangle r = rect(0, 0, 10, 10);
        h.execute(new AddShapeCommand(drawing, r));
        assertEquals(1, drawing.shapeCount());
        h.undo();
        assertEquals(0, drawing.shapeCount());
        h.redo();
        assertEquals(1, drawing.shapeCount());
        assertSame(r, drawing.shapes().get(0));
    }

    @Test void groupDeleteRestoresOrder() {
        Rectangle a = rect(0, 0, 5, 5), b = rect(10, 10, 15, 15), c = rect(20, 20, 25, 25);
        drawing.insert(a);
        drawing.insert(b);
        drawing.insert(c);
        HistoryManager h = new HistoryManager();
        h.execute(new DeleteShapesCommand(drawing, Arrays.asList(a, c)));
        assertEquals(Collections.singletonList(b), drawing.shapes());
        h.undo();
        assertEquals(Arrays.asList(a, b, c), drawing.shapes());
    }

    @Test void moveUndoRestoresCoordinates() {
        Rectangle r = rect(0, 0, 10, 10);
        drawing.insert(r);
        HistoryManager h = new HistoryManager();
        h.execute(new MoveShapesCommand(drawing, Collections.singletonList(r), 7, -3));
        assertEquals(new Rect(7, -3, 10, 10), r.bounds());
        h.undo();
        assertEquals(new Rect(0, 0, 10, 10), r.bounds());
        h.redo();
        assertEquals(new Rect(7, -3, 10, 10), r.bounds());
    }

    @Test void colorAndFillUndo() {
        Rectangle r = rect(0, 0, 10, 10);
        Line l = new Line(new Point(0, 0), new Point(3, 3));
        drawing.insert(r);
        drawing.insert(l);
        HistoryManager h = new HistoryManager();
        h.execute(new SetColorCommand(drawing, Arrays.asList(r, l), new RgbaColor(0xFFFF0000)));
        assertEquals(new RgbaColor(0xFFFF0000), r.style().color());
        h.undo();
        assertEquals(RgbaColor.BLACK, r.style().color());
        h.execute(new ToggleFillCommand(drawing, Arrays.asList(r, l)));
        assertTrue(r.style().isFilled());
        assertFalse(l.style().isFilled()); // линия не поддерживает заливку
        h.undo();
        assertFalse(r.style().isFilled());
    }

    @Test void newCommandClearsRedo() {
        HistoryManager h = new HistoryManager();
        h.execute(new AddShapeCommand(drawing, rect(0, 0, 5, 5)));
        h.undo();
        assertTrue(h.canRedo());
        h.execute(new AddShapeCommand(drawing, rect(1, 1, 6, 6)));
        assertFalse(h.canRedo());
    }
}