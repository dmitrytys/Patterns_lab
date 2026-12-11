package view.swing;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import controller.EditorController;
import controller.EditorMode;
import controller.EditorStatus;
import model.Drawing;
import model.DrawingListener;
import model.event.DrawingEvent;
import model.geom.Point;
import model.geom.Rect;
import view.render.DrawingRenderer;
import view.render.ScreenRenderer;
import view.state.CanvasState;
import view.state.CreateState;
import view.state.SelectState;

/** Холст: жесты -> состояние; diff-события модели -> частичная перерисовка. */
public final class CanvasPanel extends JPanel implements DrawingListener {
    private static final long serialVersionUID = 1L;
    private static final int REPAINT_MARGIN = 16;

    private final EditorController controller;
    private final DrawingRenderer renderer = new ScreenRenderer();
    private CanvasState state;
    private Drawing bound;

    public CanvasPanel(EditorController controller) {
        this.controller = controller;
        this.state = new SelectState(controller);
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.BLACK));
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                state.pressed(toModel(e), e.isShiftDown(), e.getClickCount());
                repaint();
            }
            @Override public void mouseDragged(MouseEvent e) { state.dragged(toModel(e)); repaint(); }
            @Override public void mouseReleased(MouseEvent e) { state.released(toModel(e)); repaint(); }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        bindKey("ENTER", "finishShape", new Runnable() {
            @Override public void run() { state.finish(); repaint(); }
        });
        bindKey("ESCAPE", "cancelAction", new Runnable() {
            @Override public void run() { state.cancel(); repaint(); }
        });
    }

    private void bindKey(String key, String name, final Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        getActionMap().put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    public void bind(Drawing drawing) {
        if (bound != null) bound.removeListener(this);
        bound = drawing;
        bound.addListener(this);
        setPreferredSize(new Dimension(drawing.size().width(), drawing.size().height()));
        revalidate();
        repaint();
    }

    
    public void syncState(EditorStatus status) {
        if (status.mode() == EditorMode.CREATING && !(state instanceof CreateState))
            state = new CreateState(controller);
        if (status.mode() == EditorMode.SELECTING && !(state instanceof SelectState))
            state = new SelectState(controller);
        repaint();
    }

    
    @Override public void onDrawingEvent(DrawingEvent event) {
        Rect area = event.affectedBounds();
        if (area == null) { repaint(); return; }
        Rect m = area.expanded(REPAINT_MARGIN);
        repaint(m.x(), m.y(), m.width(), m.height());
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bound != null) renderer.render(bound, state.overlay(), new AwtCanvas2D((Graphics2D) g));
    }

    private static Point toModel(MouseEvent e) { return new Point(e.getX(), e.getY()); }
}