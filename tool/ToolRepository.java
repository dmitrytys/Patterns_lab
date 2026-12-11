package tool;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import model.io.ShapeReader;
import model.shapes.Shape;


public final class ToolRepository implements ShapeReader {
    private final Map<String, Tool> tools = new LinkedHashMap<>();

    public void register(Tool tool) {
        Objects.requireNonNull(tool);
        if (tools.containsKey(tool.id()))
            throw new IllegalArgumentException("Duplicate tool id: " + tool.id());
        tools.put(tool.id(), tool);
    }

    public Tool get(String id) {
        Tool t = tools.get(id);
        if (t == null) throw new IllegalArgumentException("Unknown tool/shape type: " + id);
        return t;
    }

    public Collection<Tool> all() { return Collections.unmodifiableCollection(tools.values()); }

    @Override public Shape read(String type, Map<String, String> props) {
        return get(type).parse(props);
    }
}