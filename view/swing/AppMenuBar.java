package view.swing;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;

import controller.EditorMode;
import controller.EditorStatus;


public final class AppMenuBar extends JMenuBar {
    private static final long serialVersionUID = 1L;

    private final Map<AppAction, JMenuItem> items = new EnumMap<>(AppAction.class);
    private final MenuHandler handler;

    public AppMenuBar(MenuHandler handler) {
        this.handler = handler;
        JMenu file = new JMenu("File");
        file.add(item(AppAction.NEW, "img/document-new.png", KeyEvent.VK_N));
        file.add(item(AppAction.OPEN, "img/document-open.png", KeyEvent.VK_O));
        file.addSeparator();
        file.add(item(AppAction.SAVE_AS, "img/document-save-as.png", KeyEvent.VK_S));
        file.add(item(AppAction.EXPORT_PNG, "img/document-save-as.png", KeyEvent.VK_E));
        file.addSeparator();
        file.add(item(AppAction.QUIT, "img/system-log-out.png", KeyEvent.VK_Q));
        JMenu edit = new JMenu("Edit");
        edit.add(item(AppAction.UNDO, "img/edit-undo.png", KeyEvent.VK_Z));
        edit.add(item(AppAction.REDO, "img/edit-redo.png", KeyEvent.VK_Y));
        JMenu sel = new JMenu("Selection");
        sel.add(item(AppAction.SELECT_ALL, "img/edit-select-all.png", KeyEvent.VK_A));
        sel.add(item(AppAction.CLEAR_SELECTION, "img/edit-clear.png", KeyEvent.VK_C));
        JMenuItem delete = new JMenuItem(AppAction.DELETE.title());
        delete.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        delete.addActionListener(e -> handler.perform(AppAction.DELETE));
        items.put(AppAction.DELETE, delete);
        sel.add(delete);
        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem(AppAction.ABOUT.title());
        about.addActionListener(e -> handler.perform(AppAction.ABOUT));
        items.put(AppAction.ABOUT, about);
        help.add(about);
        add(file);
        add(edit);
        add(sel);
        add(help);
    }

    private JMenuItem item(AppAction action, String icon, int key) {
        JMenuItem mi = new JMenuItem(action.title());
        if (new File(icon).exists()) mi.setIcon(new ImageIcon(icon));
        mi.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        mi.addActionListener(e -> handler.perform(action));
        items.put(action, mi);
        return mi;
    }

    public void update(EditorStatus status) {
        items.get(AppAction.UNDO).setEnabled(status.canUndo());
        items.get(AppAction.REDO).setEnabled(status.canRedo());
        items.get(AppAction.DELETE).setEnabled(status.hasSelection());
        items.get(AppAction.CLEAR_SELECTION).setEnabled(status.hasSelection());
        items.get(AppAction.SELECT_ALL).setEnabled(status.mode() == EditorMode.SELECTING);
    }
}