package view.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.SpinnerNumberModel;

import controller.EditorController;
import controller.EditorStatus;
import model.geom.RgbaColor;
import tool.CreationSettings;
import tool.Tool;


public final class ToolBarPanel extends JToolBar {
    private static final long serialVersionUID = 1L;
    private static final int COLOR_BUTTON_SIZE = 44;

    private final EditorController controller;
    private final Component parent;
    private final JToggleButton selectButton;
    private final Map<String, JToggleButton> toolButtons = new LinkedHashMap<>();
    private final JButton colorButton = new JButton();
    private final JCheckBox fillCheck = new JCheckBox();
    private final JSpinner fontSpinner = new JSpinner(new SpinnerNumberModel(12, 6, 96, 1));
    private final JButton fillSelectionButton = new JButton("Fill selection");
    private Color color = Color.BLACK;

    public ToolBarPanel(EditorController controller, Component parent) {
        super("Tools", VERTICAL);
        this.controller = controller;
        this.parent = parent;
        ButtonGroup group = new ButtonGroup();
        add(Box.createRigidArea(new Dimension(10, 10)));
        add(new JLabel("Tools"));
        selectButton = toolButton("img/cursor.png", "Select");
        selectButton.setToolTipText("Select and move shapes");
        selectButton.addActionListener(e -> controller.selectMode());
        selectButton.setSelected(true);
        group.add(selectButton);
        add(selectButton);
        for (Tool t : controller.tools().all()) {
            JToggleButton b = toolButton(t.iconPath(), t.displayName());
            b.addActionListener(e -> startTool(t));
            group.add(b);
            add(b);
            toolButtons.put(t.id(), b);
        }
        add(Box.createRigidArea(new Dimension(10, 10)));
        add(new JLabel("Fill (new shapes)"));
        fillCheck.addItemListener(e -> pushSettings());
        add(fillCheck);
        fillSelectionButton.setToolTipText("Toggle fill of selected shapes");
        fillSelectionButton.addActionListener(e -> controller.toggleSelectionFill());
        fillSelectionButton.setEnabled(false);
        add(fillSelectionButton);
        add(Box.createRigidArea(new Dimension(10, 10)));
        add(new JLabel("Color"));
        colorButton.setPreferredSize(new Dimension(COLOR_BUTTON_SIZE, COLOR_BUTTON_SIZE));
        colorButton.setMaximumSize(new Dimension(COLOR_BUTTON_SIZE, COLOR_BUTTON_SIZE));
        colorButton.setBackground(color);
        colorButton.setToolTipText("Drawing color (also applies to selection)");
        colorButton.addActionListener(e -> chooseColor());
        add(colorButton);
        add(Box.createRigidArea(new Dimension(10, 10)));
        add(new JLabel("Font"));
        fontSpinner.setPreferredSize(new Dimension(60, 24));
        fontSpinner.setMaximumSize(new Dimension(60, 24));
        fontSpinner.addChangeListener(e -> pushSettings());
        add(fontSpinner);
    }

    private void startTool(Tool t) {
        CreationSettings s = controller.settings();
        if (t.requiresText()) {
            String text = JOptionPane.showInputDialog(parent, "Text to be inserted:");
            if (text == null || text.isEmpty()) { selectButton.setSelected(true); return; }
            s = s.withText(text);
        }
        controller.setSettings(s);
        controller.startTool(t.id());
    }

    private void chooseColor() {
        Color chosen = JColorChooser.showDialog(this, "Color", color);
        if (chosen == null) return;
        color = chosen;
        colorButton.setBackground(chosen);
        pushSettings();
        controller.setSelectionColor(new RgbaColor(chosen.getRGB()));
    }

    private void pushSettings() {
        controller.setSettings(new CreationSettings(new RgbaColor(color.getRGB()),
            fillCheck.isSelected(), (Integer) fontSpinner.getValue(), controller.settings().text()));
    }

    
    public void update(EditorStatus status) {
        if (status.activeToolId() == null) selectButton.setSelected(true);
        else {
            JToggleButton b = toolButtons.get(status.activeToolId());
            if (b != null) b.setSelected(true);
        }
        fillSelectionButton.setEnabled(status.hasSelection());
    }

    private static JToggleButton toolButton(String iconPath, String title) {
        JToggleButton b = new JToggleButton();
        if (new File(iconPath).exists()) b.setIcon(new ImageIcon(iconPath));
        else b.setText(title);
        b.setToolTipText(title);
        return b;
    }
}