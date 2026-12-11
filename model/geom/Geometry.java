package model.geom;


public interface Geometry {
    void paint(Canvas2D canvas);
    Rect bounds();
}