package view.state;

import model.geom.Point;
import view.render.RenderOverlay;

/** Состояние холста. Типы — чистые (без Swing), состояние переиспользуемо в JavaFX/CLI. */
public interface CanvasState {
    void pressed(Point p, boolean additive, int clickCount);
    void dragged(Point p);
    void released(Point p);
    default void finish() { }
    default void cancel() { }
    RenderOverlay overlay();
}