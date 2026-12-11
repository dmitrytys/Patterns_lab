package tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import model.geom.Point;
import model.geom.Rect;
import model.shapes.Freehand;
import model.shapes.Polygon;
import model.shapes.Shape;
import tool.CreationSettings;
import tool.FreehandTool;
import tool.LineTool;
import tool.PolygonTool;
import tool.RectangleTool;
import tool.ToolSession;

class ToolsTest {

    @Test void dragSessionBuildsOnRelease() {
        ToolSession s = new RectangleTool().newSession(CreationSettings.DEFAULT);
        assertNull(s.result());
        s.press(new Point(1, 1));
        s.drag(new Point(5, 5));
        assertNotNull(s.preview());
        assertNull(s.result());
        s.release(new Point(10, 8));
        Shape built = s.result();
        assertNotNull(built);
        assertEquals("rect", built.type());
        assertEquals(new Rect(1, 1, 9, 7), built.bounds());
    }

    @Test void zeroSizeDragProducesNothing() {
        ToolSession s = new LineTool().newSession(CreationSettings.DEFAULT);
        s.press(new Point(3, 3));
        s.release(new Point(3, 3));
        assertNull(s.result());
    }

    @Test void polygonSessionCollectsAnyNumberOfVertices() {
        ToolSession s = new PolygonTool().newSession(CreationSettings.DEFAULT);
        s.press(new Point(0, 0)); s.release(new Point(0, 0));
        s.press(new Point(10, 0)); s.release(new Point(10, 0));
        s.finish();
        assertNull(s.result()); // меньше 3 вершин — не готово
        s.press(new Point(12, 6)); s.release(new Point(12, 6));
        s.press(new Point(5, 8)); s.release(new Point(5, 8));
        assertNotNull(s.preview());
        s.finish();
        Polygon p = (Polygon) s.result();
        assertEquals(4, p.vertices().size());
    }

    @Test void freehandSessionCollectsPath() {
        ToolSession s = new FreehandTool().newSession(CreationSettings.DEFAULT);
        s.press(new Point(0, 0));
        s.drag(new Point(5, 0));
        s.drag(new Point(10, 3));
        s.release(new Point(12, 4));
        Freehand f = (Freehand) s.result();
        assertNotNull(f);
        assertTrue(f.points().size() >= 3);
    }
}