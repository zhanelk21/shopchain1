package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import java.awt.*;
import javax.swing.*;

/** Терезенің төменгі оң жағында қысқа уақытқа шығатын хабарлама. */
public final class Toast extends JComponent {
    private final String text;
    private final Color accent;

    private Toast(String text, Color accent) {
        this.text = text; this.accent = accent;
        setFont(Theme.font(13.5f, Font.BOLD));
        FontMetrics fm = getFontMetrics(getFont());
        setSize(fm.stringWidth(text) + 62, 46);
    }

    public static void show(Component anchor, String text, boolean success) {
        JRootPane root = SwingUtilities.getRootPane(anchor);
        if (root == null) return;
        JLayeredPane lp = root.getLayeredPane();
        Toast t = new Toast(text, success ? Theme.SUCCESS : Theme.DANGER);
        t.setLocation(lp.getWidth() - t.getWidth() - 28, lp.getHeight() - t.getHeight() - 28);
        lp.add(t, JLayeredPane.POPUP_LAYER);
        lp.repaint();
        Timer timer = new Timer(2800, e -> { lp.remove(t); lp.repaint(); });
        timer.setRepeats(false);
        timer.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(15, 23, 42, 240));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.setColor(accent);
        g2.fillOval(16, getHeight() / 2 - 5, 10, 10);
        g2.setColor(Color.WHITE);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 38, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
