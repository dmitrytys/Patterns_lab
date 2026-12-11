package view.swing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import model.Drawing;
import view.render.ExportRenderer;
import view.render.RenderOverlay;


public final class PngExporter {
    private PngExporter() { }

    public static void export(File file, Drawing drawing) throws IOException {
        BufferedImage image = new BufferedImage(drawing.size().width(), drawing.size().height(),
            BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
            new ExportRenderer().render(drawing, RenderOverlay.empty(), new AwtCanvas2D(g));
        } finally {
            g.dispose();
        }
        ImageIO.write(image, "png", file);
    }
}