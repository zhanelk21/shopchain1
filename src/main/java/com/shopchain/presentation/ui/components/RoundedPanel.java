package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import java.awt.*;
import javax.swing.JPanel;

/** Жұмсақ көлеңкесі бар дөңгеленген «карточка». */
public class RoundedPanel extends JPanel {
    public static final int SHADOW = 4;
    private final int arc;

    public RoundedPanel(LayoutManager layout, int arc) {
        super(layout);
        this.arc = arc;
        setOpaque(false);
    }
    public RoundedPanel(LayoutManager layout) { this(layout, 18); }

    /** Ішкі бос орын (төменгі көлеңке орнын қоса). */
    public RoundedPanel padded(int top, int left, int bottom, int right) {
        setBorder(javax.swing.BorderFactory.createEmptyBorder(top, left, bottom + SHADOW, right));
        return this;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1, h = getHeight() - SHADOW - 1;
        if (!Theme.dark) {
            for (int i = SHADOW; i >= 1; i--) {
                g2.setColor(new Color(15, 23, 42, 7));
                g2.fillRoundRect(i - 1, i, w - 2 * (i - 1), h, arc, arc);
            }
        }
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(0, 0, w, h, arc, arc);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, w, h, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
