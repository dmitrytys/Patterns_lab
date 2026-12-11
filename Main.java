import javax.swing.SwingUtilities;

import model.geom.DefaultTextMeasurer;
import tool.EllipseTool;
import tool.FreehandTool;
import tool.LineTool;
import tool.PolygonTool;
import tool.RectangleTool;
import tool.TextTool;
import tool.ToolRepository;
import tool.TriangleTool;
import view.swing.SwingApp;

public final class Main {
    public static void main(String[] args) {
        ToolRepository tools = new ToolRepository();
        tools.register(new LineTool());
        tools.register(new RectangleTool());
        tools.register(new EllipseTool());
        tools.register(new TriangleTool());
        tools.register(new TextTool(new DefaultTextMeasurer()));
        tools.register(new PolygonTool());
        tools.register(new FreehandTool());
        SwingUtilities.invokeLater(() -> new SwingApp(tools));
    }
}