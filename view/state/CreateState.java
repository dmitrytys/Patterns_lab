package view.state;

import java.util.Objects;

import controller.EditorController;
import model.geom.Point;
import view.render.RenderOverlay;

/** Создание примитива: жесты делегируются активной сессии-строителю контроллера. */
public final class CreateState implements CanvasState {
    private final EditorController controller;

    public CreateState(EditorController controller) {
        this.controller = Objects.requireNonNull(controller);
    }

    @Override public void pressed(Point p, boolean additive, int clickCount) {
        if (clickCount >= 2) controller.finishTool();
        else controller.toolPress(p);
    }

    @Override public void dragged(Point p) { controller.toolDrag(p); }
    @Override public void released(Point p) { controller.toolRelease(p); }
    @Override public void finish() { controller.finishTool(); }
    @Override public void cancel() { controller.selectMode(); }

    @Override public RenderOverlay overlay() {
        return new RenderOverlay(controller.selection(),
            controller.previewGeometry(), controller.previewStyle(), Point.ORIGIN);
    }
}