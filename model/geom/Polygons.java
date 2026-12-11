package model.geom;

import java.util.List;


public final class Polygons {
    private Polygons() { }

    public static Rect bounds(List<Point> points) {
        if (points.isEmpty()) throw new IllegalArgumentException("Empty point list");
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Point p : points) {
            minX = Math.min(minX, p.x()); minY = Math.min(minY, p.y());
            maxX = Math.max(maxX, p.x()); maxY = Math.max(maxY, p.y());
        }
        return new Rect(minX, minY, maxX - minX, maxY - minY);
    }

   
    public static boolean contains(List<Point> polygon, Point p, int tolerance) {
        if (!bounds(polygon).contains(p, tolerance)) return false;
        boolean inside = false;
        int n = polygon.size();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            Point a = polygon.get(j), b = polygon.get(i);
            if ((a.y() > p.y()) != (b.y() > p.y())) {
                double xCross = a.x() + (double) (p.y() - a.y()) * (b.x() - a.x()) / (b.y() - a.y());
                if (p.x() < xCross) inside = !inside;
            }
        }
        if (inside) return true;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            if (distanceToSegment(polygon.get(j), polygon.get(i), p) <= tolerance) return true;
        }
        return false;
    }

    public static double distanceToSegment(Point a, Point b, Point p) {
        double dx = b.x() - a.x(), dy = b.y() - a.y();
        double len2 = dx * dx + dy * dy;
        double t = len2 == 0 ? 0 : ((p.x() - a.x()) * dx + (p.y() - a.y()) * dy) / len2;
        t = Math.max(0, Math.min(1, t));
        return Math.hypot(p.x() - (a.x() + t * dx), p.y() - (a.y() + t * dy));
    }
}