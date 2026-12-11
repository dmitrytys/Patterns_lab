package controller;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import model.Drawing;
import model.DrawingListener;
import model.Selection;
import model.SelectionListener;
import model.command.AddShapeCommand;
import model.command.Command;
import model.command.DeleteShapesCommand;
import model.command.HistoryManager;
import model.command.MoveShapesCommand;
import model.command.SetColorCommand;
import model.command.ToggleFillCommand;
import model.event.DrawingEvent;
import model.event.SelectionEvent;
import model.event.ShapeRemoved;
import model.geom.Geometry;
import model.geom.Point;
import model.geom.RgbaColor;
import model.geom.Size;
import model.io.DrawingIO;
import model.shapes.Shape;
import model.shapes.ShapeStyle;
import tool.CreationSettings;
import tool.ToolRepository;
import tool.ToolSession;


public final class EditorController {
    private final ToolRepository tools;
    private final HistoryManager history = new HistoryManager();
    private final Selection selection = new Selection();
    private final List<EditorListener> listeners = new ArrayList<>();

    private Drawing drawing;
    private EditorMode mode = EditorMode.SELECTING;
    private String activeToolId;
    private ToolSession session;
    private CreationSettings settings = CreationSettings.DEFAULT;
    private EditorStatus lastStatus;

    
    private final DrawingListener modelWatcher = new DrawingListener() {
        @Override public void onDrawingEvent(DrawingEvent event) {
            if (event instanceof ShapeRemoved) selection.remove(((ShapeRemoved) event).shape());
        }
    };
    private final SelectionListener selectionWatcher = new SelectionListener() {
        @Override public void onSelectionChanged(SelectionEvent event) { publishStatus(); }
    };

    public EditorController(ToolRepository tools) {
        this.tools = Objects.requireNonNull(tools);
        selection.addListener(selectionWatcher);
    }

    public void addListener(EditorListener l) { if (!listeners.contains(l)) listeners.add(l); }
    public void removeListener(EditorListener l) { listeners.remove(l); }

    public Drawing drawing() { return drawing; }
    public Selection selection() { return selection; }
    public ToolRepository tools() { return tools; }
    public CreationSettings settings() { return settings; }
    public void setSettings(CreationSettings s) { settings = Objects.requireNonNull(s); }

   

    public void newDrawing(Size size) { replaceDrawing(new Drawing(size)); }

    public void open(File file) throws IOException { replaceDrawing(DrawingIO.open(file, tools)); }

    public void save(File file) throws IOException { DrawingIO.save(file, requireDrawing()); }

    public void replaceDrawing(Drawing d) {
        Objects.requireNonNull(d);
        selectMode();
        if (drawing != null) drawing.removeListener(modelWatcher);
        drawing = d;
        drawing.addListener(modelWatcher);
        history.clear();
        selection.clear();
        for (EditorListener l : new ArrayList<>(listeners)) l.documentChanged(d);
        publishStatus();
    }

   

    public void startTool(String toolId) {
        requireDrawing();
        cancelSession();
        selection.clear();
        session = tools.get(toolId).newSession(settings);
        activeToolId = toolId;
        mode = EditorMode.CREATING;
        publishStatus();
    }

    public void selectMode() {
        cancelSession();
        activeToolId = null;
        mode = EditorMode.SELECTING;
        publishStatus();
    }

    public void toolPress(Point p) { requireMode(EditorMode.CREATING); session.press(p); commitIfReady(); }
    public void toolDrag(Point p) { requireMode(EditorMode.CREATING); session.drag(p); }
    public void toolRelease(Point p) { requireMode(EditorMode.CREATING); session.release(p); commitIfReady(); }
    public void finishTool() { requireMode(EditorMode.CREATING); session.finish(); commitIfReady(); }

    private void commitIfReady() {
        Shape result = session.result();
        if (result != null) {
            run(new AddShapeCommand(drawing, result));
            selectMode();
        }
    }

    private void cancelSession() {
        if (session != null) { session.cancel(); session = null; }
    }

    

    public void selectAt(Point p, boolean additive) {
        requireMode(EditorMode.SELECTING);
        Shape hit = requireDrawing().shapeAt(p);
        if (additive) {
            if (hit != null) {
                if (selection.contains(hit)) selection.remove(hit);
                else selection.add(hit);
            }
        } else {
            if (hit == null) selection.clear();
            else if (!selection.contains(hit)) { selection.clear(); selection.add(hit); }
        }
    }

    public void selectAll() {
        requireMode(EditorMode.SELECTING);
        selection.addAll(requireDrawing().shapes());
    }

    public void clearSelection() { selection.clear(); }

    

    public void deleteSelection() {
        requireMode(EditorMode.SELECTING);
        if (selection.isEmpty()) return;
        run(new DeleteShapesCommand(drawing, selection.asList()));
        selection.clear();
    }

    public void moveSelection(int dx, int dy) {
        requireMode(EditorMode.SELECTING);
        if (selection.isEmpty() || (dx == 0 && dy == 0)) return;
        run(new MoveShapesCommand(drawing, selection.asList(), dx, dy));
    }

    public void setSelectionColor(RgbaColor color) {
        if (selection.isEmpty()) return;
        run(new SetColorCommand(drawing, selection.asList(), color));
    }

    public void toggleSelectionFill() {
        if (selection.isEmpty()) return;
        run(new ToggleFillCommand(drawing, selection.asList()));
    }

    public void undo() {
        requireMode(EditorMode.SELECTING);
        if (history.canUndo()) { history.undo(); publishStatus(); }
    }

    public void redo() {
        requireMode(EditorMode.SELECTING);
        if (history.canRedo()) { history.redo(); publishStatus(); }
    }

   

    public Geometry previewGeometry() { return session == null ? null : session.preview(); }
    public ShapeStyle previewStyle() { return settings.style(); }

    

    private void run(Command c) { history.execute(c); publishStatus(); }

    private Drawing requireDrawing() {
        if (drawing == null) throw new IllegalStateException("No document");
        return drawing;
    }

    private void requireMode(EditorMode expected) {
        if (mode != expected)
            throw new IllegalStateException("Action allowed only in " + expected + ", current: " + mode);
    }

    private void publishStatus() {
        EditorStatus status = new EditorStatus(mode, activeToolId,
            mode == EditorMode.SELECTING && history.canUndo(),
            mode == EditorMode.SELECTING && history.canRedo(),
            !selection.isEmpty());
        if (status.equals(lastStatus)) return;
        lastStatus = status;
        for (EditorListener l : new ArrayList<>(listeners)) l.statusChanged(status);
    }
}