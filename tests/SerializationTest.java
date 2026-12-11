package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Drawing;
import model.geom.DefaultTextMeasurer;
import model.geom.Point;
import model.geom.RgbaColor;
import model.geom.Size;
import model.io.DrawingIO;
import model.shapes.Ellipse;
import model.shapes.Freehand;
import model.shapes.Line;
import model.shapes.Polygon;
import model.shapes.Rectangle;
import model.shapes.Shape;
import model.shapes.Text;
import model.shapes.Triangle;
import tool.EllipseTool;
import tool.FreehandTool;
import tool.LineTool;
import tool.PolygonTool;
import tool.RectangleTool;
import tool.TextTool;
import tool.ToolRepository;
import tool.TriangleTool;

class SerializationTest {
    @TempDir Path temp;

    private ToolRepository repository() {
        ToolRepository t = new ToolRepository();
        t.register(new LineTool());
        t.register(new RectangleTool());
        t.register(new EllipseTool());
        t.register(new TriangleTool());
        t.register(new TextTool(new DefaultTextMeasurer()));
        t.register(new PolygonTool());
        t.register(new FreehandTool());
        return t;
    }

    @Test void roundTripAllShapes() throws IOException {
        Drawing d = new Drawing(new Size(300, 200));
        Line line = new Line(new Point(1, 2), new Point(30, 40));
        line.setStyle(line.style().withColor(new RgbaColor(0xFF112233)));
        Rectangle r = Rectangle.between(new Point(5, 5), new Point(50, 60));
        r.setStyle(r.style().withFilled(true));
        Ellipse e = Ellipse.between(new Point(10, 10), new Point(80, 90));
        Triangle tr = Triangle.between(new Point(0, 0), new Point(20, 30));
        String tricky = "a;b|c=d\\e\nsecond line";
        Text text = new Text(new Point(7, 40), tricky, 14, new DefaultTextMeasurer());
        Polygon p = new Polygon(Arrays.asList(new Point(0, 0), new Point(10, 0), new Point(5, 8)));
        Freehand f = new Freehand(Arrays.asList(new Point(0, 0), new Point(3, 4), new Point(6, 1)));
        for (Shape s : new Shape[]{line, r, e, tr, text, p, f}) d.insert(s);

        File file = temp.resolve("test.draw").toFile();
        DrawingIO.save(file, d);
        Drawing loaded = DrawingIO.open(file, repository());

        assertEquals(d.size(), loaded.size());
        assertEquals(d.shapeCount(), loaded.shapeCount());
        List<Shape> before = d.shapes(), after = loaded.shapes();
        for (int i = 0; i < before.size(); i++) {
            assertEquals(before.get(i).type(), after.get(i).type());
            assertEquals(before.get(i).serialize(), after.get(i).serialize());
            assertEquals(before.get(i).bounds(), after.get(i).bounds());
        }
        assertEquals(tricky, ((Text) after.get(4)).text()); 
    }

    @Test void unknownTypeFailsWithContext() throws IOException {
        File file = temp.resolve("bad.draw").toFile();
        DrawingIO.save(file, new Drawing(new Size(10, 10)));
        try (FileWriter w = new FileWriter(file, true)) { w.write("unicorn|a=0,0\n"); }
        IOException ex = assertThrows(IOException.class, () -> DrawingIO.open(file, repository()));
        assertTrue(ex.getMessage().contains("line 2"));
    }

    @Test void emptyFileFails() throws IOException {
        File file = temp.resolve("empty.draw").toFile();
        new FileOutputStream(file).close();
        assertThrows(IOException.class, () -> DrawingIO.open(file, repository()));
    }
}