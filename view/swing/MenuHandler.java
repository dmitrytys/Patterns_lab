package view.swing;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import controller.EditorController;
import model.geom.Size;


public final class MenuHandler {
    private final EditorController controller;
    private final Component parent;
    private final Map<AppAction, Runnable> actions = new EnumMap<>(AppAction.class);

    public MenuHandler(EditorController controller, Component parent) {
        this.controller = controller;
        this.parent = parent;
        actions.put(AppAction.NEW, this::newDrawing);
        actions.put(AppAction.OPEN, this::open);
        actions.put(AppAction.SAVE_AS, this::save);
        actions.put(AppAction.EXPORT_PNG, this::exportPng);
        actions.put(AppAction.QUIT, () -> System.exit(0));
        actions.put(AppAction.UNDO, controller::undo);
        actions.put(AppAction.REDO, controller::redo);
        actions.put(AppAction.SELECT_ALL, controller::selectAll);
        actions.put(AppAction.CLEAR_SELECTION, controller::clearSelection);
        actions.put(AppAction.DELETE, controller::deleteSelection);
        actions.put(AppAction.ABOUT, this::about);
    }

    public void perform(AppAction action) { actions.get(action).run(); }

    private void newDrawing() {
        NewDrawingDialog dialog = new NewDrawingDialog();
        Size size = dialog.getNewSize();
        if (size != null) controller.newDrawing(size);
    }

    private void open() {
        File f = chooseFile("Draw files", "draw", true);
        if (f == null) return;
        try { controller.open(f); }
        catch (IOException ex) { error("Could not open the drawing: " + ex.getMessage()); }
    }

    private void save() {
        File f = chooseFile("Draw files", "draw", false);
        if (f == null) return;
        try { controller.save(f); }
        catch (IOException ex) { error("Could not save the drawing: " + ex.getMessage()); }
    }

    private void exportPng() {
        File f = chooseFile("Portable Network Graphics", "png", false);
        if (f == null) return;
        try { PngExporter.export(f, controller.drawing()); }
        catch (IOException ex) { error("Could not export the drawing: " + ex.getMessage()); }
    }

    private void about() {
        JOptionPane.showMessageDialog(parent,
            "Draw — учебный векторный редактор (итоговая версия).",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private File chooseFile(String desc, String ext, boolean open) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter(desc, ext));
        if (!open) fc.setSelectedFile(new File("new." + ext));
        int res = open ? fc.showOpenDialog(parent) : fc.showSaveDialog(parent);
        return res == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}