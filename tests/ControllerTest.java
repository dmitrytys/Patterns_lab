package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import controller.EditorController;
import controller.EditorListener;
import controller.EditorMode;
import controller.EditorStatus;
import model.Drawing;
import model.geom.Point;
import model.geom.Rect;
import model.geom.Size;
import tool.EllipseTool;
import tool.FreehandTool;
import tool.LineTool;
import tool.PolygonTool;
import tool.RectangleTool;
import tool.ToolRepository;
import tool.TriangleTool;

class ControllerTest {
    private EditorController controller;

    @BeforeEach void setUp() {
        ToolRepository tools = new ToolRepository();
        tools.register(new LineTool());
        tools.register(new RectangleTool());
        tools.register(new EllipseTool());
        tools.register(new TriangleTool());
        tools.register(new PolygonTool());
        tools.register(new FreehandTool());
        controller = new EditorController(tools);
        controller.newDrawing(new Size(100, 100));
    }

    @Test void creationGoesThroughHistory() {
        controller.startTool("rect");
        controller.toolPress(new Point(0, 0));
        controller.toolRelease(new Point(10, 10));
        assertEquals(1, controller.drawing().shapeCount());
        controller.undo();
        assertEquals(0, controller.drawing().shapeCount());
        controller.redo();
        assertEquals(1, controller.drawing().shapeCount());
    }

    @Test void undoForbiddenWhileCreating() {
        controller.startTool("polygon");
        assertThrows(IllegalStateException.class, controller::undo);
    }

    @Test void selectionClearedWhenShapeRemoved() {
        controller.startTool("rect");
        controller.toolPress(new Point(0, 0));
        controller.toolRelease(new Point(10, 10));
        controller.selectAt(new Point(5, 5), false);
        assertEquals(1, controller.selection().size());
        controller.deleteSelection();
        assertTrue(controller.selection().isEmpty());
        controller.undo();
        assertEquals(1, controller.drawing().shapeCount());
    }

    @Test void moveIsSingleVersionedCommand() {
        controller.startTool("rect");
        controller.toolPress(new Point(0, 0));
        controller.toolRelease(new Point(10, 10));
        controller.selectAt(new Point(5, 5), false);
        controller.moveSelection(5, 5);
        assertEquals(new Rect(5, 5, 10, 10), controller.drawing().shapes().get(0).bounds());
        controller.undo();
        assertEquals(new Rect(0, 0, 10, 10), controller.drawing().shapes().get(0).bounds());
    }

    @Test void statusReportsAvailableActions() {
        List<EditorStatus> statuses = new ArrayList<>();
        controller.addListener(new EditorListener() {
            @Override public void documentChanged(Drawing document) { }
            @Override public void statusChanged(EditorStatus status) { statuses.add(status); }
        });
        controller.startTool("line");
        EditorStatus last = statuses.get(statuses.size() - 1);
        assertEquals(EditorMode.CREATING, last.mode());
        assertEquals("line", last.activeToolId());
        assertFalse(last.canUndo());
        controller.toolPress(new Point(0, 0));
        controller.toolRelease(new Point(5, 5));
        last = statuses.get(statuses.size() - 1);
        assertEquals(EditorMode.SELECTING, last.mode());
        assertTrue(last.canUndo());
    }
}