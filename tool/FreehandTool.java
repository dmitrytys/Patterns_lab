package tool;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import model.geom.Geometry;
import model.geom.PathGeometry;
import model.geom.Point;
import model.shapes.Freehand;
import model.shapes.Shape;
import model.shapes.ShapeStyle;


public final class FreehandTool implements Tool {
    @Override public String id() { return "freehand"; }
    @Override public String displayName() { return "Freehand"; }
    @Override public String iconPath() { return "img/freehand.png"; }

    @Override public ToolSession newSession(CreationSettings settings) { return new Session(settings); }

    @Override public Shape parse(Map<String, String> props) {
        Freehand f = new Freehand(Point.parseList(props.get("points")));
        f.setStyle(ShapeStyle.fromProps(props));
        return f;
    }

    private static final class Session implements ToolSession {
        private static final double MIN_SEGMENT = 2.0;

        private final CreationSettings settings;
        private final List<Point> points = new ArrayList<>();
        private boolean done;

        Session(CreationSettings settings) { this.settings = settings; }

        @Override public void press(Point p) { points.clear(); done = false; points.add(p); }

        @Override public void drag(Point p) {
            if (!points.isEmpty()
                && points.get(points.size() - 1).distanceTo(p) >= MIN_SEGMENT) points.add(p);
        }

        @Override public void release(Point p) {
            if (points.isEmpty()) return;
            if (!points.get(points.size() - 1).equals(p)) points.add(p);
            done = points.size() >= 2;
        }

        @Override public void cancel() { points.clear(); done = false; }

        @Override public Geometry preview() {
            return points.size() >= 2 ? new PathGeometry(points, false, false) : null;
        }

        @Override public Shape result() {
            if (!done) return null;
            Freehand f = new Freehand(points);
            f.setStyle(settings.style());
            return f;
        }
    }
}