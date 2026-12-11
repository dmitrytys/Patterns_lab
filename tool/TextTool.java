package tool;

import java.util.Map;
import java.util.Objects;

import model.geom.Point;
import model.geom.TextMeasurer;
import model.shapes.Shape;
import model.shapes.ShapeStyle;
import model.shapes.Text;

public final class TextTool implements Tool {
    private final TextMeasurer measurer;

    public TextTool(TextMeasurer measurer) { this.measurer = Objects.requireNonNull(measurer); }

    @Override public String id() { return "text"; }
    @Override public String displayName() { return "Text"; }
    @Override public String iconPath() { return "img/text.png"; }
    @Override public boolean requiresText() { return true; }

    @Override public ToolSession newSession(CreationSettings settings) {
        return new Session(settings, measurer);
    }

    @Override public Shape parse(Map<String, String> props) {
        Text t = new Text(Point.parse(props.get("baseline")), props.get("text"),
                          Integer.parseInt(props.get("size")), measurer);
        t.setStyle(ShapeStyle.fromProps(props));
        return t;
    }

   
    private static final class Session implements ToolSession {
        private final CreationSettings settings;
        private final TextMeasurer measurer;
        private Shape built;

        Session(CreationSettings settings, TextMeasurer measurer) {
            this.settings = settings;
            this.measurer = measurer;
        }

        @Override public void press(Point p) {
            String text = settings.text();
            if (text == null || text.isEmpty()) return;
            Text t = new Text(p, text, settings.fontSize(), measurer);
            t.setStyle(settings.style());
            built = t;
        }
        @Override public void drag(Point p) { }
        @Override public void release(Point p) { }
        @Override public model.geom.Geometry preview() { return null; }
        @Override public Shape result() { return built; }
    }
}