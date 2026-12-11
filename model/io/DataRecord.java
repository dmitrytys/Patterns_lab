package model.io;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;


public final class DataRecord {
    private final String name;
    private final Map<String, String> props;

    public DataRecord(String name, Map<String, String> props) {
        this.name = Objects.requireNonNull(name);
        this.props = Collections.unmodifiableMap(new LinkedHashMap<>(props));
    }

    public String name() { return name; }
    public Map<String, String> props() { return props; }
}