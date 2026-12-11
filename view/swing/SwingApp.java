package view.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JScrollPane;

import controller.EditorController;
import controller.EditorListener;
import controller.EditorStatus;
import model.Drawing;
import model.geom.Size;
import tool.ToolRepository;


public final class SwingApp extends JFrame implements EditorListener {
    private static final long serialVersionUID = 1L;
    private static final int DEFAULT_WIDTH = 500;
    private static final int DEFAULT_HEIGHT = 380;
    private static final int SCROLL_MARGIN = 100;

    private final EditorController controller;
    private final CanvasPanel canvas;
    private final JScrollPane scrollPane;
    private final ToolBarPanel toolBar;
    private final AppMenuBar menuBar;

    public SwingApp(ToolRepository tools) {
        setTitle("Draw 1.0");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        controller = new EditorController(tools);
        canvas = new CanvasPanel(controller);
        toolBar = new ToolBarPanel(controller, this);
        menuBar = new AppMenuBar(new MenuHandler(controller, this));
        setJMenuBar(menuBar);
        scrollPane = new JScrollPane(canvas);
        getContentPane().add(toolBar, BorderLayout.WEST);
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        controller.addListener(this);
        controller.newDrawing(new Size(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override public void documentChanged(Drawing document) {
        canvas.bind(document);
        scrollPane.setPreferredSize(new Dimension(
            document.size().width() + SCROLL_MARGIN,
            document.size().height() + SCROLL_MARGIN));
        pack();
    }

    @Override public void statusChanged(EditorStatus status) {
        menuBar.update(status);
        toolBar.update(status);
        canvas.syncState(status);
    }
}