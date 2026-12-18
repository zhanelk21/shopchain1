package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class ModernTextField extends JTextField {
    private final String placeholder;

    public ModernTextField(String placeholder) { this(placeholder, 18); }

    public ModernTextField(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(Theme.font(14, Font.PLAIN));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.PRIMARY);
        setSelectionColor(Theme.alpha(Theme.PRIMARY, 70));
        setSelectedTextColor(Theme.TEXT);
        setBorder(new EmptyBorder(9, 13, 9, 13));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(38, d.height));
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.SURFACE_ALT);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        boolean focus = isFocusOwner();
        g2.setColor(focus ? Theme.PRIMARY : Theme.BORDER);
        g2.setStroke(new BasicStroke(focus ? 1.8f : 1f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && placeholder != null) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            p.setColor(Theme.alpha(Theme.MUTED, 200));
            p.setFont(getFont());
            Insets in = getInsets();
            p.drawString(placeholder, in.left, (getHeight() + p.getFontMetrics().getAscent() - p.getFontMetrics().getDescent()) / 2);
            p.dispose();
        }
    }
}
