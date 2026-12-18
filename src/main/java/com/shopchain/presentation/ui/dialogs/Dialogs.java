package com.shopchain.presentation.ui.dialogs;

import com.shopchain.presentation.ui.components.ModernButton;
import com.shopchain.presentation.ui.theme.Theme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class Dialogs {
    private Dialogs() { }

    public static boolean confirm(Component parent, String title, String message, String yesLabel) {
        boolean[] result = {false};
        ModernDialog d = new ModernDialog(SwingUtilities.getWindowAncestor(parent), title, null);
        d.body.add(text(message, 340), BorderLayout.CENTER);
        d.footer.add(ModernDialog.button("Жоқ", ModernButton.Kind.SECONDARY, d::dispose));
        d.footer.add(ModernDialog.button(yesLabel, ModernButton.Kind.DANGER, () -> { result[0] = true; d.dispose(); }));
        d.showCentered();
        return result[0];
    }

    public static void error(Component parent, String message) {
        ModernDialog d = new ModernDialog(SwingUtilities.getWindowAncestor(parent), "Қате", null);
        d.body.add(text(message, 360), BorderLayout.CENTER);
        d.footer.add(ModernDialog.button("Жабу", ModernButton.Kind.PRIMARY, d::dispose));
        d.showCentered();
    }

    private static JLabel text(String message, int width) {
        JLabel l = new JLabel("<html><body style='width:" + width + "px'>" + message.replace("<", "&lt;") + "</body></html>");
        l.setFont(Theme.font(14, Font.PLAIN));
        l.setForeground(Theme.TEXT);
        l.setBorder(new EmptyBorder(0, 0, 8, 0));
        return l;
    }
}
