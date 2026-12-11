package view.state;

import java.util.Objects;

import controller.EditorController;
import model.geom.Point;
import view.render.RenderOverlay;

/**
 * Выделение и перемещение. Перетаскивание — только ПРЕВЬЮ (смещение в overlay);
 * модель меняется одной командой на release. Esc отменяет перетаскивание.
 */
public final class SelectState implements CanvasState {
    private final EditorController controller;
    private Point last;
    private Point delta = Point.ORIGIN;

    public SelectState(EditorController controller) {
        this.controller = Objects.requireNonNull(controller);
    }

    @Override public void pressed(Point p, boolean additive, int clickCount) {
        last = p;
        delta = Point.ORIGIN;
        controller.selectAt(p, additive);
    }

    @Override public void dragged(Point p) {
        if (last == null || controller.selection().isEmpty()) return;
        delta = delta.translate(p.x() - last.x(), p.y() - last.y());
        last = p;
    }

    @Override public void released(Point p) {
        if (last == null) return;
        delta = delta.translate(p.x() - last.x(), p.y() - last.y());
        Point d = delta;
        last = null;
        delta = Point.ORIGIN;
        controller.moveSelection(d.x(), d.y());
    }

    @Override public void cancel() { last = null; delta = Point.ORIGIN; }

    @Override public RenderOverlay overlay() {
        return new RenderOverlay(controller.selection(), null, null, delta);
    }
}