package tool;

import model.geom.Geometry;
import model.geom.Point;
import model.shapes.Shape;


public interface ToolSession {
    void press(Point p);
    void drag(Point p);
    void release(Point p);
    default void finish() { }
    default void cancel() { }
    Geometry preview();
    Shape result();
}