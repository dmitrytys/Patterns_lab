package tool;

import java.util.Map;

import model.geom.Point;
import model.geom.Rect;
import model.shapes.Rectangle;
import model.shapes.Shape;
import model.shapes.ShapeStyle;

public final class RectangleTool implements Tool {
    @Override public String id() { return "rect"; }
    @Override public String displayName() { return "Rectangle"; }
    @Override public String iconPath() { return "img/rectangle.png"; }

    @Override public ToolSession newSession(CreationSettings settings) { return new Session(settings); }

    @Override public Shape parse(Map<String, String> props) {
        Rectangle r = new Rectangle(Rect.parse(props.get("bounds")));
        r.setStyle(ShapeStyle.fromProps(props));
        return r;
    }

    private static final class Session extends AbstractDragSession {
        private final CreationSettings settings;
        Session(CreationSettings settings) { this.settings = settings; }
        @Override protected Shape buildShape(Point a, Point b) {
            Rectangle r = Rectangle.between(a, b);
            r.setStyle(settings.style());
            return r;
        }
    }
}