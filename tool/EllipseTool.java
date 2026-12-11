package tool;

import java.util.Map;

import model.geom.Point;
import model.geom.Rect;
import model.shapes.Ellipse;
import model.shapes.Shape;
import model.shapes.ShapeStyle;

public final class EllipseTool implements Tool {
    @Override public String id() { return "ellipse"; }
    @Override public String displayName() { return "Ellipse"; }
    @Override public String iconPath() { return "img/circle.png"; }

    @Override public ToolSession newSession(CreationSettings settings) { return new Session(settings); }

    @Override public Shape parse(Map<String, String> props) {
        Ellipse e = new Ellipse(Rect.parse(props.get("bounds")));
        e.setStyle(ShapeStyle.fromProps(props));
        return e;
    }

    private static final class Session extends AbstractDragSession {
        private final CreationSettings settings;
        Session(CreationSettings settings) { this.settings = settings; }
        @Override protected Shape buildShape(Point a, Point b) {
            Ellipse e = Ellipse.between(a, b);
            e.setStyle(settings.style());
            return e;
        }
    }
}