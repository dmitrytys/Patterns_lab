package model.io;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public final class PropertyCodec {
    private PropertyCodec() { }

    public static String encode(String name, Map<String, String> props) {
        StringBuilder sb = new StringBuilder(escape(name));
        for (Map.Entry<String, String> e : props.entrySet()) {
            sb.append('|').append(escape(e.getKey())).append('=').append(escape(e.getValue()));
        }
        return sb.toString();
    }

    public static DataRecord decode(String line) {
        List<String> parts = splitUnescaped(line, '|');
        String name = unescape(parts.get(0));
        if (name.isEmpty()) throw new IllegalArgumentException("Empty record name");
        Map<String, String> props = new LinkedHashMap<>();
        for (int i = 1; i < parts.size(); i++) {
            String part = parts.get(i);
            int eq = indexOfUnescaped(part, '=');
            if (eq <= 0) throw new IllegalArgumentException("Bad property: \"" + part + "\"");
            props.put(unescape(part.substring(0, eq)), unescape(part.substring(eq + 1)));
        }
        return new DataRecord(name, props);
    }

    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '|':  sb.append("\\p");  break;
                case '=':  sb.append("\\e");  break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                default:   sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\') { sb.append(c); continue; }
            i++;
            if (i >= s.length()) throw new IllegalArgumentException("Dangling escape in \"" + s + "\"");
            char e = s.charAt(i);
            switch (e) {
                case '\\': sb.append('\\'); break;
                case 'p':  sb.append('|');  break;
                case 'e':  sb.append('=');  break;
                case 'n':  sb.append('\n'); break;
                case 'r':  sb.append('\r'); break;
                default: throw new IllegalArgumentException("Unknown escape \\" + e);
            }
        }
        return sb.toString();
    }

    private static List<String> splitUnescaped(String s, char sep) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (escaped) { cur.append(c); escaped = false; }
            else if (c == '\\') { cur.append(c); escaped = true; }
            else if (c == sep) { out.add(cur.toString()); cur.setLength(0); }
            else cur.append(c);
        }
        out.add(cur.toString());
        return out;
    }

    private static int indexOfUnescaped(String s, char target) {
        boolean escaped = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (escaped) escaped = false;
            else if (c == '\\') escaped = true;
            else if (c == target) return i;
        }
        return -1;
    }
}