package com.shopchain.presentation.ui.dialogs;

import com.shopchain.presentation.ui.components.ModernButton;
import com.shopchain.presentation.ui.theme.Theme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Барлық диалогтардың бірыңғай көрінісі: тақырып, мазмұн, төменгі батырмалар. */
public class ModernDialog extends JDialog {
    protected final JPanel body = new JPanel(new BorderLayout());
    protected final JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

    public ModernDialog(Window owner, String title, String subtitle) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.SURFACE);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.SURFACE);
        header.setBorder(new EmptyBorder(22, 26, 14, 26));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(20, Font.BOLD));
        t.setForeground(Theme.TEXT);
        header.add(t);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel s = new JLabel(subtitle);
            s.setFont(Theme.font(13, Font.PLAIN));
            s.setForeground(Theme.MUTED);
            s.setBorder(new EmptyBorder(4, 0, 0, 0));
            header.add(s);
        }
        body.setBackground(Theme.SURFACE);
        body.setBorder(new EmptyBorder(4, 26, 12, 26));
        footer.setBackground(Theme.SURFACE_ALT);
        footer.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER), new EmptyBorder(14, 26, 14, 16)));

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public void showCentered() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    public static ModernButton button(String text, ModernButton.Kind kind, Runnable r) {
        ModernButton b = new ModernButton(text, kind);
        b.addActionListener(e -> r.run());
        return b;
    }
}
