package com.shopchain.presentation.ui.dialogs;

import com.shopchain.presentation.ui.components.ModernButton;
import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.AsyncRunner;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Форма диалогы. Деректер EDT-те оқылады, сақтау әрекеті фон ағынында орындалады. */
public class FormDialog extends ModernDialog {
    @FunctionalInterface public interface Action { void run() throws Exception; }
    /** EDT-те өріс мәндерін оқып, фонда орындалатын әрекетті қайтарады. */
    @FunctionalInterface public interface Saver { Action prepare() throws Exception; }

    private final JPanel fields = new JPanel(new GridBagLayout());
    private final JLabel error = new JLabel(" ");
    private final ModernButton saveBtn = new ModernButton("Сақтау", ModernButton.Kind.PRIMARY);
    private int row;
    private boolean saved;

    public FormDialog(Window owner, String title, String subtitle, int width) {
        super(owner, title, subtitle);
        fields.setBackground(Theme.SURFACE);
        error.setFont(Theme.font(12.5f, Font.PLAIN));
        error.setForeground(Theme.DANGER);
        error.setBorder(new EmptyBorder(8, 0, 0, 0));
        body.add(fields, BorderLayout.CENTER);
        body.add(error, BorderLayout.SOUTH);
        body.setPreferredSize(new Dimension(width, body.getPreferredSize().height));
        footer.add(button("Бас тарту", ModernButton.Kind.SECONDARY, this::dispose));
        footer.add(saveBtn);
    }

    private JPanel cell(String label, JComponent c) { return cell(new JLabel(label), c); }

    private JPanel cell(JLabel l, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Theme.SURFACE);
        l.setFont(Theme.font(12.5f, Font.BOLD));
        l.setForeground(Theme.MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    public <C extends JComponent> C add(String label, C c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = row++; g.gridwidth = 2; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 14, 0);
        fields.add(cell(label, c), g);
        return c;
    }

    /** Белгісі кейін өзгертілетін өріс (мысалы, тауар түріне қарай). */
    public <C extends JComponent> C add(JLabel label, C c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = row++; g.gridwidth = 2; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 14, 0);
        fields.add(cell(label, c), g);
        return c;
    }

    public void addPair(String l1, JComponent c1, String l2, JComponent c2) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row++; g.weightx = 0.5; g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.insets = new Insets(0, 0, 14, 7); fields.add(cell(l1, c1), g);
        g.gridx = 1; g.insets = new Insets(0, 7, 14, 0); fields.add(cell(l2, c2), g);
    }

    public void setSaveLabel(String text) { saveBtn.setText(text); }

    /** Диалогты ашады; сақтау сәтті болса true қайтарады. */
    public boolean open(Saver saver) {
        saveBtn.addActionListener(e -> {
            error.setText(" ");
            final Action action;
            try {
                action = saver.prepare();
            } catch (Exception ex) {
                error.setText(message(ex));
                return;
            }
            saveBtn.setEnabled(false);
            AsyncRunner.run(() -> { action.run(); return Boolean.TRUE; },
                    ok -> { saved = true; dispose(); },
                    ex -> { saveBtn.setEnabled(true); error.setText(message(ex)); });
        });
        getRootPane().setDefaultButton(saveBtn);
        showCentered();
        return saved;
    }

    private static String message(Exception e) { return e.getMessage() == null ? e.toString() : e.getMessage(); }
}
