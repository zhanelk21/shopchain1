package com.shopchain;

import com.shopchain.presentation.ui.MainFrame;
import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.AppEvents;
import com.shopchain.presentation.ui.util.AsyncRunner;
import java.awt.Rectangle;
import java.util.prefs.Preferences;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Main {
    private static final Preferences PREFS = Preferences.userNodeForPackage(Main.class);
    private static AppContext context;
    private static MainFrame frame;

    private Main() { }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAADefaults", "on");
        System.setProperty("swing.aatext", "true");
        Theme.apply(PREFS.getBoolean("dark", false));
        // дерекқорды фон ағынында дайындаймыз, терезені EDT-те ашамыз
        AsyncRunner.run(AppContext::start, ctx -> {
            context = ctx;
            frame = new MainFrame(ctx, Main::toggleTheme);
            frame.setVisible(true);
        }, e -> {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Қолданбаны іске қосу мүмкін болмады:\n" + e.getMessage(), "Қате", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        });
    }

    private static void toggleTheme() {
        SwingUtilities.invokeLater(() -> {
            boolean dark = !Theme.dark;
            PREFS.putBoolean("dark", dark);
            MainFrame old = frame;
            Rectangle bounds = old.getBounds();
            int state = old.getExtendedState();
            AppEvents.clear();
            Theme.apply(dark);
            frame = new MainFrame(context, Main::toggleTheme);
            frame.setBounds(bounds);
            frame.setExtendedState(state);
            frame.setVisible(true);
            old.dispose();
        });
    }
}
