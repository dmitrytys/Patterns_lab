package tool;

import java.util.Map;

import model.shapes.Shape;


abstract class Tool {
    String id();
    String displayName();
    String iconPath();
    default boolean requiresText() { return false; }
    ToolSession newSession(CreationSettings settings);
    Shape parse(Map<String, String> props);
}
