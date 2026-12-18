package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import java.awt.*;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class ModernScrollBarUI extends BasicScrollBarUI {
    @Override protected JButton createDecreaseButton(int o) { return zero(); }
    @Override protected JButton createIncreaseButton(int o) { return zero(); }
    private JButton zero() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
    @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
    @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.alpha(Theme.MUTED, isThumbRollover() ? 150 : 90));
        boolean vertical = scrollbar.getOrientation() == java.awt.Adjustable.VERTICAL;
        if (vertical) g2.fillRoundRect(r.x + 3, r.y + 2, 6, r.height - 4, 6, 6);
        else g2.fillRoundRect(r.x + 2, r.y + 3, r.width - 4, 6, 6, 6);
        g2.dispose();
    }
    @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(12, 12); }
}
