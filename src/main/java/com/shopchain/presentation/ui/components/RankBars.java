package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComponent;

/** Ең көп сатылған тауарлар: көлденең жолақтар. */
public class RankBars extends JComponent {
    private Map<String, Integer> data = new LinkedHashMap<>();

    public RankBars() { setPreferredSize(new Dimension(160, 200)); }
    public void setData(Map<String, Integer> d) { data = d; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int max = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        int rowH = 38, y = 4, i = 0, w = getWidth();
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            g2.setFont(Theme.font(12.5f, Font.PLAIN));
            FontMetrics fm = g2.getFontMetrics();
            String name = e.getKey();
            while (fm.stringWidth(name) > w - 80 && name.length() > 4) name = name.substring(0, name.length() - 2);
            if (!name.equals(e.getKey())) name += "…";
            g2.setColor(Theme.TEXT);
            g2.drawString(name, 0, y + fm.getAscent());
            String val = e.getValue() + " дана";
            g2.setColor(Theme.MUTED);
            g2.drawString(val, w - fm.stringWidth(val), y + fm.getAscent());
            int by = y + 18, bh = 8;
            g2.setColor(Theme.alpha(Theme.BORDER, 220));
            g2.fill(new RoundRectangle2D.Double(0, by, w, bh, bh, bh));
            g2.setColor(Theme.CHART[i % Theme.CHART.length]);
            g2.fill(new RoundRectangle2D.Double(0, by, Math.max(bh, w * (e.getValue() / (double) max)), bh, bh, bh));
            y += rowH;
            i++;
        }
        g2.dispose();
    }
}
