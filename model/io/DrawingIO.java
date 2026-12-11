package model.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import model.Drawing;
import model.geom.Size;
import model.shapes.Shape;


public final class DrawingIO {
    private static final String HEADER = "drawing";
    private static final String FORMAT_VERSION = "2";

    private DrawingIO() { }

    public static void save(File file, Drawing drawing) throws IOException {
        try (BufferedWriter out = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            Map<String, String> header = new LinkedHashMap<>();
            header.put("version", FORMAT_VERSION);
            header.put("width", Integer.toString(drawing.size().width()));
            header.put("height", Integer.toString(drawing.size().height()));
            out.write(PropertyCodec.encode(HEADER, header));
            out.newLine();
            for (Shape s : drawing) {
                out.write(PropertyCodec.encode(s.type(), s.serialize()));
                out.newLine();
            }
        }
    }

    public static Drawing open(File file, ShapeReader reader) throws IOException {
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String first = in.readLine();
            if (first == null) throw new IOException("Empty file: " + file);
            DataRecord header = decodeRecord(first, 1, file);
            if (!HEADER.equals(header.name())) throw new IOException("Not a drawing file: " + file);
            if (!FORMAT_VERSION.equals(header.props().get("version")))
                throw new IOException("Unsupported format version in " + file);
            Drawing drawing;
            try {
                drawing = new Drawing(new Size(
                    Integer.parseInt(header.props().get("width")),
                    Integer.parseInt(header.props().get("height"))));
            } catch (RuntimeException e) {
                throw new IOException("Bad header in " + file + ": " + e.getMessage(), e);
            }
            String line;
            int lineNo = 1;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                DataRecord record = decodeRecord(line, lineNo, file);
                try {
                    drawing.insert(reader.read(record.name(), record.props()));
                } catch (RuntimeException e) {
                    throw new IOException(file + ", line " + lineNo + ": " + e.getMessage(), e);
                }
            }
            return drawing;
        }
    }

    private static DataRecord decodeRecord(String line, int lineNo, File file) throws IOException {
        try {
            return PropertyCodec.decode(line);
        } catch (RuntimeException e) {
            throw new IOException(file + ", line " + lineNo + ": " + e.getMessage(), e);
        }
    }
}