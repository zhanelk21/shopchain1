package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.Icons;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class StatCard extends RoundedPanel {
    private final JLabel value = new JLabel("—");
    private final JLabel hint = new JLabel(" ");

    public StatCard(String title, String icon, Color accent) {
        super(new BorderLayout(16, 0));
        padded(18, 18, 18, 14);
        JComponent bubble = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.alpha(accent, Theme.dark ? 55 : 32));
                g2.fillRoundRect(0, 0, 50, 50, 16, 16);
                Icons.paint(g2, icon, 13, 13, 24, accent);
                g2.dispose();
            }
        };
        bubble.setPreferredSize(new Dimension(50, 50));
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(bubble, BorderLayout.NORTH);

        JLabel t = new JLabel(title);
        t.setFont(Theme.font(12.5f, Font.BOLD));
        t.setForeground(Theme.MUTED);
        value.setFont(Theme.font(22, Font.BOLD));
        value.setForeground(Theme.TEXT);
        hint.setFont(Theme.font(12, Font.PLAIN));
        hint.setForeground(Theme.MUTED);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBorder(new EmptyBorder(0, 0, 0, 0));
        text.add(t); text.add(Box.createVerticalStrut(2)); text.add(value); text.add(hint);
        add(left, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
    }
    public void set(String v, String h) { value.setText(v); hint.setText(h == null || h.isEmpty() ? " " : h); }
}
