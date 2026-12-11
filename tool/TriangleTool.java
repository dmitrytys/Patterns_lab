package tool;

import java.util.Map;

import model.geom.Point;
import model.shapes.Shape;
import model.shapes.ShapeStyle;
import model.shapes.Triangle;

public final class TriangleTool implements Tool {
    @Override public String id() { return "triangle"; }
    @Override public String displayName() { return "Triangle"; }
    @Override public String iconPath() { return "img/triangle.png"; }

    @Override public ToolSession newSession(CreationSettings settings) { return new Session(settings); }

    @Override public Shape parse(Map<String, String> props) {
        Triangle t = new Triangle(Point.parse(props.get("p1")),
                                  Point.parse(props.get("p2")),
                                  Point.parse(props.get("p3")));
        t.setStyle(ShapeStyle.fromProps(props));
        return t;
    }

    private static final class Session extends AbstractDragSession {
        private final CreationSettings settings;
        Session(CreationSettings settings) { this.settings = settings; }
        @Override protected Shape buildShape(Point a, Point b) {
            Triangle t = Triangle.between(a, b);
            t.setStyle(settings.style());
            return t;
        }
    }
}