package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.Fmt;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;

/** Күндер бойынша түсім бағандық диаграммасы (тінтуір үстінде мәнді көрсетеді). */
public class BarChart extends JComponent {
    private Map<LocalDate, BigDecimal> data = new LinkedHashMap<>();
    private int hover = -1;

    public BarChart() {
        setPreferredSize(new Dimension(240, 240));
        MouseAdapter m = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { hover = indexAt(e.getX()); repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = -1; repaint(); }
        };
        addMouseMotionListener(m);
        addMouseListener(m);
    }
    public void setData(Map<LocalDate, BigDecimal> d) { data = d; repaint(); }

    private static final int L = 50, R = 8, T = 14, B = 28;

    private int indexAt(int x) {
        int n = data.size();
        if (n == 0) return -1;
        double slot = (getWidth() - L - R) / (double) n;
        int i = (int) ((x - L) / slot);
        return i < 0 || i >= n ? -1 : i;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), n = data.size();
        if (n == 0) { g2.dispose(); return; }
        List<LocalDate> keys = new ArrayList<>(data.keySet());
        double max = data.values().stream().mapToDouble(BigDecimal::doubleValue).max().orElse(1);
        double step = niceStep(max / 4);
        double top = Math.max(step * 4, step);
        int plotH = h - T - B;
        g2.setFont(Theme.font(11.5f, Font.PLAIN));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = T + plotH - (int) (plotH * (i * step) / top);
            g2.setColor(Theme.alpha(Theme.BORDER, i == 0 ? 255 : 170));
            g2.drawLine(L, y, w - R, y);
            g2.setColor(Theme.MUTED);
            String s = Fmt.compact(i * step);
            g2.drawString(s, L - 8 - fm.stringWidth(s), y + fm.getAscent() / 2 - 1);
        }
        double slot = (w - L - R) / (double) n;
        double bw = Math.min(30, slot * 0.58);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM");
        for (int i = 0; i < n; i++) {
            double v = data.get(keys.get(i)).doubleValue();
            int bh = (int) Math.round(plotH * v / top);
            double x = L + slot * i + (slot - bw) / 2;
            int y = T + plotH - bh;
            boolean hv = i == hover;
            if (bh > 0) {
                Color c = Theme.PRIMARY;
                g2.setPaint(new GradientPaint(0, y, hv ? c : Theme.alpha(c, 235), 0, y + bh, Theme.alpha(c, hv ? 190 : 120)));
                java.awt.geom.Area bar = new java.awt.geom.Area(new RoundRectangle2D.Double(x, y, bw, bh, 9, 9));
                if (bh > 9) bar.add(new java.awt.geom.Area(new Rectangle2D.Double(x, y + bh - 9, bw, 9)));
                g2.fill(bar);
            }
            g2.setColor(hv ? Theme.TEXT : Theme.MUTED);
            if (slot >= 38 || i % 2 == 0) {
                String lbl = keys.get(i).format(f);
                g2.drawString(lbl, (float) (x + bw / 2 - fm.stringWidth(lbl) / 2.0), h - 8);
            }
        }
        if (hover >= 0 && hover < n) {
            double v = data.get(keys.get(hover)).doubleValue();
            String s = keys.get(hover).format(f) + "  ·  " + Fmt.money(BigDecimal.valueOf(v));
            g2.setFont(Theme.font(12.5f, Font.BOLD));
            FontMetrics fb = g2.getFontMetrics();
            int tw = fb.stringWidth(s) + 20, th = 28;
            double cx = L + slot * hover + slot / 2;
            int tx = (int) Math.max(L, Math.min(w - R - tw, cx - tw / 2.0));
            int bh = (int) Math.round(plotH * v / top);
            int ty = Math.max(2, T + plotH - bh - th - 8);
            g2.setColor(new Color(15, 23, 42, 235));
            g2.fillRoundRect(tx, ty, tw, th, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawString(s, tx + 10, ty + (th + fb.getAscent() - fb.getDescent()) / 2);
        }
        g2.dispose();
    }

    private static double niceStep(double raw) {
        if (raw <= 0) return 1;
        double mag = Math.pow(10, Math.floor(Math.log10(raw)));
        double r = raw / mag;
        double nice = r <= 1 ? 1 : r <= 2 ? 2 : r <= 2.5 ? 2.5 : r <= 5 ? 5 : 10;
        return nice * mag;
    }
}
