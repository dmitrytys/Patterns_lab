package tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import controller.EditorController;
import model.geom.Point;
import model.geom.Rect;
import model.geom.Size;
import tool.RectangleTool;
import tool.ToolRepository;
import view.state.SelectState;

class SelectStateTest {
    private EditorController withRect() {
        ToolRepository tools = new ToolRepository();
        tools.register(new RectangleTool());
        EditorController c = new EditorController(tools);
        c.newDrawing(new Size(100, 100));
        c.startTool("rect");
        c.toolPress(new Point(0, 0));
        c.toolRelease(new Point(10, 10));
        c.selectAt(new Point(5, 5), false);
        return c;
    }

    @Test void dragIsPreviewOnlyUntilRelease() {
        EditorController c = withRect();
        SelectState s = new SelectState(c);
        s.pressed(new Point(5, 5), false, 1);
        s.dragged(new Point(15, 9));
        assertEquals(new Point(10, 4), s.overlay().moveDelta());
        assertEquals(new Rect(0, 0, 10, 10), c.drawing().shapes().get(0).bounds());

        s.released(new Point(20, 12));
        assertEquals(new Rect(15, 7, 10, 10), c.drawing().shapes().get(0).bounds());
        c.undo();
        assertEquals(new Rect(0, 0, 10, 10), c.drawing().shapes().get(0).bounds());
    }

    @Test void escapeCancelsDrag() {
        EditorController c = withRect();
        SelectState s = new SelectState(c);
        s.pressed(new Point(5, 5), false, 1);
        s.dragged(new Point(15, 9));
        s.cancel();
        assertEquals(Point.ORIGIN, s.overlay().moveDelta());
        s.released(new Point(50, 50));
        assertEquals(new Rect(0, 0, 10, 10), c.drawing().shapes().get(0).bounds());
    }
}
