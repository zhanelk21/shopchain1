package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.Icons;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;

/** Бүйірлік мәзірдің бір тармағы. */
public class NavItem extends JComponent {
    private final String icon;
    private String label;
    private boolean selected, hover;

    public NavItem(String icon, String label, Runnable onClick) {
        this.icon = icon; this.label = label;
        setPreferredSize(new Dimension(220, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
        });
    }
    public void setSelected(boolean s) { selected = s; repaint(); }
    public void setLabel(String l) { label = l; repaint(); }
    public void setIconName(String i) { /* белгіше өзгермейді */ }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (selected || hover) {
            g2.setColor(selected ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_HOVER);
            g2.fillRoundRect(0, 2, w, h - 4, 14, 14);
        }
        if (selected) {
            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(0, 12, 4, h - 24, 4, 4);
        }
        Color c = selected ? Color.WHITE : Theme.SIDEBAR_TEXT;
        Icons.paint(g2, icon, 18, (h - 22) / 2, 22, c);
        g2.setColor(c);
        g2.setFont(Theme.font(14, selected ? Font.BOLD : Font.PLAIN));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, 54, (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
