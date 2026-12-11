package tool;

import java.util.Map;

import model.geom.Point;
import model.shapes.Line;
import model.shapes.Shape;
import model.shapes.ShapeStyle;

public final class LineTool implements Tool {
    @Override public String id() { return "line"; }
    @Override public String displayName() { return "Line"; }
    @Override public String iconPath() { return "img/line.png"; }

    @Override public ToolSession newSession(CreationSettings settings) { return new Session(settings); }

    @Override public Shape parse(Map<String, String> props) {
        Line line = new Line(Point.parse(props.get("a")), Point.parse(props.get("b")));
        line.setStyle(ShapeStyle.fromProps(props));
        return line;
    }

    private static final class Session extends AbstractDragSession {
        private final CreationSettings settings;
        Session(CreationSettings settings) { this.settings = settings; }
        @Override protected Shape buildShape(Point a, Point b) {
            Line line = new Line(a, b);
            line.setStyle(settings.style());
            return line;
        }
    }
}