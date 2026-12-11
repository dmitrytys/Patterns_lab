package view.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import model.geom.Canvas2D;
import model.geom.Point;
import model.geom.Rect;
import model.geom.RgbaColor;


public final class AwtCanvas2D implements Canvas2D {
    private final Graphics2D g;
    private final Deque<AffineTransform> transforms = new ArrayDeque<>();

    public AwtCanvas2D(Graphics2D g) {
        this.g = g;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    @Override public void setColor(RgbaColor color) { g.setColor(new Color(color.argb(), true)); }
    @Override public void setStrokeWidth(float width) { g.setStroke(new BasicStroke(width)); }

    @Override public void drawPath(List<Point> points, boolean closed, boolean filled) {
        int n = points.size();
        int extra = closed && !filled ? 1 : 0;
        int[] xs = new int[n + extra];
        int[] ys = new int[n + extra];
        for (int i = 0; i < n; i++) {
            xs[i] = points.get(i).x();
            ys[i] = points.get(i).y();
        }
        if (extra == 1) { xs[n] = xs[0]; ys[n] = ys[0]; }
        if (filled) g.fillPolygon(xs, ys, n);
        else g.drawPolyline(xs, ys, n + extra);
    }

    @Override public void drawOval(Rect b, boolean filled) {
        if (filled) g.fillOval(b.x(), b.y(), b.width(), b.height());
        else g.drawOval(b.x(), b.y(), b.width(), b.height());
    }

    @Override public void drawText(String text, Point baseline, int fontSize) {
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, fontSize));
        g.drawString(text, baseline.x(), baseline.y());
    }

    @Override public void save() { transforms.push(g.getTransform()); }
    @Override public void translate(int dx, int dy) { g.translate(dx, dy); }
    @Override public void restore() { g.setTransform(transforms.pop()); }
}