package view.swing;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import model.geom.Size;


public final class NewDrawingDialog extends JDialog implements ActionListener {
    private static final long serialVersionUID = 1L;

    private final JSpinner widthSpinner = new JSpinner(new SpinnerNumberModel(600, 10, 4096, 1));
    private final JSpinner heightSpinner = new JSpinner(new SpinnerNumberModel(450, 10, 4096, 1));
    private final JButton ok = new JButton("OK");
    private final JButton cancel = new JButton("Cancel");
    private Size result;

    public NewDrawingDialog() {
        setTitle("Drawing size");
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        JPanel row = new JPanel();
        row.add(new JLabel("Width"));
        row.add(widthSpinner);
        getContentPane().add(row);
        row = new JPanel();
        row.add(new JLabel("Height"));
        row.add(heightSpinner);
        getContentPane().add(row);
        row = new JPanel();
        row.add(ok);
        row.add(cancel);
        getContentPane().add(row);
        ok.addActionListener(this);
        cancel.addActionListener(this);
        setModal(true);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override public void actionPerformed(ActionEvent e) {
        if (e.getSource() == ok) {
            result = new Size((Integer) widthSpinner.getValue(), (Integer) heightSpinner.getValue());
        }
        setVisible(false);
        dispose();
    }

    public Size getNewSize() { return result; }
}