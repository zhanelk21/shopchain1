package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

public class ModernButton extends JButton {
    public enum Kind { PRIMARY, SECONDARY, DANGER, GHOST }

    private final Kind kind;
    private boolean hover, pressed;

    public ModernButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.font(13.5f, Font.BOLD));
        setBorder(new EmptyBorder(9, 18, 9, 18));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(switch (kind) {
            case PRIMARY, DANGER -> Color.WHITE;
            case SECONDARY, GHOST -> Theme.TEXT;
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }
    public ModernButton(String text) { this(text, Kind.PRIMARY); }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(38, d.height));
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean on = isEnabled();
        Color bg = switch (kind) {
            case PRIMARY -> hover ? Theme.PRIMARY_HOVER : Theme.PRIMARY;
            case DANGER -> hover ? Theme.DANGER.darker() : Theme.DANGER;
            case SECONDARY -> hover ? Theme.SURFACE_ALT : Theme.SURFACE;
            case GHOST -> hover ? Theme.SURFACE_ALT : Theme.alpha(Theme.SURFACE, 0);
        };
        if (!on) bg = Theme.alpha(bg, 110);
        if (pressed && on) bg = bg.darker();
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (kind == Kind.SECONDARY) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }
        g2.dispose();
        if (!on) setForeground(Theme.alpha(kind == Kind.PRIMARY || kind == Kind.DANGER ? Color.WHITE : Theme.MUTED, 170));
        super.paintComponent(g);
    }
}
