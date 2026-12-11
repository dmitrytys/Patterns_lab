package tool;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import model.geom.Geometry;
import model.geom.PathGeometry;
import model.geom.Point;
import model.shapes.Polygon;
import model.shapes.Shape;
import model.shapes.ShapeStyle;


public final class PolygonTool implements Tool {
    @Override public String id() { return "polygon"; }
    @Override public String displayName() { return "Polygon"; }
    @Override public String iconPath() { return "img/polygon.png"; }

    @Override public ToolSession newSession(CreationSettings settings) { return new Session(settings); }

    @Override public Shape parse(Map<String, String> props) {
        Polygon p = new Polygon(Point.parseList(props.get("points")));
        p.setStyle(ShapeStyle.fromProps(props));
        return p;
    }

    private static final class Session implements ToolSession {
        private static final int MIN_VERTICES = 3;

        private final CreationSettings settings;
        private final List<Point> vertices = new ArrayList<>();
        private Point cursor;
        private boolean finished;

        Session(CreationSettings settings) { this.settings = settings; }

        @Override public void press(Point p) { if (!finished) vertices.add(p); }
        @Override public void drag(Point p) { cursor = p; }
        @Override public void release(Point p) { cursor = p; }
        @Override public void finish() { if (vertices.size() >= MIN_VERTICES) finished = true; }
        @Override public void cancel() { vertices.clear(); cursor = null; finished = false; }

        @Override public Geometry preview() {
            if (vertices.isEmpty()) return null;
            List<Point> pts = new ArrayList<>(vertices);
            if (cursor != null && !cursor.equals(vertices.get(vertices.size() - 1))) pts.add(cursor);
            if (pts.size() < 2) return null;
            return new PathGeometry(pts, pts.size() >= MIN_VERTICES, false);
        }

        @Override public Shape result() {
            if (!finished) return null;
            Polygon p = new Polygon(vertices);
            p.setStyle(settings.style());
            return p;
        }
    }
}