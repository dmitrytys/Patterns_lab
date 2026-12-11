package model.geom;

import java.util.List;


public interface Canvas2D {
    void setColor(RgbaColor color);
    void setStrokeWidth(float width);
    void drawPath(List<Point> points, boolean closed, boolean filled);
    void drawOval(Rect bounds, boolean filled);
    void drawText(String text, Point baseline, int fontSize);
    void save();
    void translate(int dx, int dy);
    void restore();
}