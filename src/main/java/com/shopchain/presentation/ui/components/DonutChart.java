package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.Fmt;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComponent;

/** Филиалдар бойынша түсім үлесі: сақина диаграмма + аңыз. */
public class DonutChart extends JComponent {
    private Map<String, BigDecimal> data = new LinkedHashMap<>();

    public DonutChart() { setPreferredSize(new Dimension(200, 240)); }
    public void setData(Map<String, BigDecimal> d) { data = d; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double total = data.values().stream().mapToDouble(BigDecimal::doubleValue).sum();
        int w = getWidth(), h = getHeight();
        int size = Math.min(h - 70, w - 20);
        size = Math.max(size, 80);
        int x = (w - size) / 2, y = 6;
        float stroke = size * 0.17f;
        Shape ring = new Arc2D.Double(x + stroke / 2, y + stroke / 2, size - stroke, size - stroke, 0, 360, Arc2D.OPEN);
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL));
        g2.setColor(Theme.alpha(Theme.BORDER, 200));
        g2.draw(ring);
        double start = 90;
        int i = 0;
        if (total > 0) {
            for (Map.Entry<String, BigDecimal> e : data.entrySet()) {
                double ext = -360 * e.getValue().doubleValue() / total;
                g2.setColor(Theme.CHART[i % Theme.CHART.length]);
                g2.draw(new Arc2D.Double(x + stroke / 2, y + stroke / 2, size - stroke, size - stroke, start, ext + (ext < -3 ? 1.2 : 0), Arc2D.OPEN));
                start += ext;
                i++;
            }
        }
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(size * 0.15f, Font.BOLD));
        String big = Fmt.compact(total) + " ₸";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(big, x + (size - fm.stringWidth(big)) / 2, y + size / 2 + fm.getAscent() / 4);
        g2.setColor(Theme.MUTED);
        g2.setFont(Theme.font(11.5f, Font.PLAIN));
        fm = g2.getFontMetrics();
        String sub = "жалпы түсім";
        g2.drawString(sub, x + (size - fm.stringWidth(sub)) / 2, y + size / 2 + fm.getAscent() / 4 + 18);

        // аңыз
        int ly = y + size + 18;
        i = 0;
        int colW = w / Math.max(1, Math.min(2, data.size()));
        int idx = 0;
        for (Map.Entry<String, BigDecimal> e : data.entrySet()) {
            int lx = 10 + (idx % 2) * colW;
            int yy = ly + (idx / 2) * 20;
            g2.setColor(Theme.CHART[i % Theme.CHART.length]);
            g2.fillOval(lx, yy - 9, 9, 9);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(12, Font.PLAIN));
            String pct = total == 0 ? "0%" : Math.round(e.getValue().doubleValue() * 100 / total) + "%";
            String name = e.getKey();
            FontMetrics f2 = g2.getFontMetrics();
            int maxW = colW - 58;
            while (f2.stringWidth(name) > maxW && name.length() > 4) name = name.substring(0, name.length() - 2);
            g2.drawString(name + (name.length() < e.getKey().length() ? "…" : ""), lx + 15, yy);
            g2.setColor(Theme.MUTED);
            g2.drawString(pct, lx + colW - 40, yy);
            i++; idx++;
        }
        g2.dispose();
    }
}
