package com.shopchain.presentation.ui.util;

import java.awt.*;
import java.awt.geom.*;

/** Сыртқы сурет файлдарынсыз, векторлық түрде салынатын белгішелер (24×24 торында). */
public final class Icons {
    private Icons() { }

    public static void paint(Graphics2D g0, String name, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        double s = size / 24.0;
        g.scale(s, s);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name) {
            case "dashboard" -> {
                g.draw(new RoundRectangle2D.Double(3.5, 3.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(13.5, 3.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(3.5, 13.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(13.5, 13.5, 7, 7, 2.5, 2.5));
            }
            case "store" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(3.5, 9.5); p.lineTo(5.5, 4); p.lineTo(18.5, 4); p.lineTo(20.5, 9.5);
                p.curveTo(20.5, 12, 16.5, 12, 16.5, 9.5); p.curveTo(16.5, 12, 12, 12, 12, 9.5);
                p.curveTo(12, 12, 7.5, 12, 7.5, 9.5); p.curveTo(7.5, 12, 3.5, 12, 3.5, 9.5);
                g.draw(p);
                g.draw(new Line2D.Double(5, 12.5, 5, 20.5)); g.draw(new Line2D.Double(19, 12.5, 19, 20.5));
                g.draw(new Line2D.Double(5, 20.5, 19, 20.5));
                g.draw(new RoundRectangle2D.Double(9.5, 15, 5, 5.5, 1, 1));
            }
            case "box" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 3); p.lineTo(20, 7.5); p.lineTo(20, 16.5); p.lineTo(12, 21); p.lineTo(4, 16.5); p.lineTo(4, 7.5); p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(4, 7.5, 12, 12)); g.draw(new Line2D.Double(20, 7.5, 12, 12)); g.draw(new Line2D.Double(12, 12, 12, 21));
            }
            case "layers" -> {
                for (int i = 0; i < 3; i++) {
                    double dy = i * 5.2;
                    Path2D p = new Path2D.Double();
                    p.moveTo(12, 4 + dy - (i == 0 ? 0 : 0)); p.lineTo(21, 8 + dy - 1.2); p.lineTo(12, 12 + dy - 2.4); p.lineTo(3, 8 + dy - 1.2); p.closePath();
                    if (i == 0) g.draw(p); else { g.draw(new Line2D.Double(3, 8 + dy - 1.2, 12, 12 + dy - 2.4)); g.draw(new Line2D.Double(12, 12 + dy - 2.4, 21, 8 + dy - 1.2)); }
                }
            }
            case "users" -> {
                g.draw(new Ellipse2D.Double(8, 4, 8, 8));
                Path2D p = new Path2D.Double(); p.moveTo(4, 20.5); p.curveTo(4, 14.5, 20, 14.5, 20, 20.5); g.draw(p);
            }
            case "badge" -> {
                g.draw(new RoundRectangle2D.Double(3.5, 5, 17, 14, 3, 3));
                g.draw(new Ellipse2D.Double(7, 8.5, 4, 4));
                g.draw(new Line2D.Double(13.5, 10, 17.5, 10)); g.draw(new Line2D.Double(13.5, 13.5, 17.5, 13.5));
                g.draw(new Line2D.Double(7, 16.5, 11, 16.5));
            }
            case "cart" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 4.5); p.lineTo(5.8, 4.5); p.lineTo(8, 15.5); p.lineTo(18, 15.5); p.lineTo(19.8, 8); p.lineTo(6.5, 8);
                g.draw(p);
                g.fill(new Ellipse2D.Double(8.6, 18, 2.6, 2.6)); g.fill(new Ellipse2D.Double(15.4, 18, 2.6, 2.6));
            }
            case "sun" -> {
                g.draw(new Ellipse2D.Double(7.5, 7.5, 9, 9));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.draw(new Line2D.Double(12 + Math.cos(a) * 6.8, 12 + Math.sin(a) * 6.8, 12 + Math.cos(a) * 9.2, 12 + Math.sin(a) * 9.2));
                }
            }
            case "moon" -> {
                Area a = new Area(new Ellipse2D.Double(4, 4, 16, 16));
                a.subtract(new Area(new Ellipse2D.Double(9.5, 1.5, 15, 15)));
                g.fill(a);
            }
            case "money" -> {
                g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g.draw(new Line2D.Double(8.5, 9, 15.5, 9)); g.draw(new Line2D.Double(12, 9, 12, 17)); g.draw(new Line2D.Double(8.5, 12.5, 15.5, 12.5));
            }
            case "receipt" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(5.5, 3.5); p.lineTo(18.5, 3.5); p.lineTo(18.5, 20.5); p.lineTo(16, 19); p.lineTo(14, 20.5); p.lineTo(12, 19); p.lineTo(10, 20.5); p.lineTo(8, 19); p.lineTo(5.5, 20.5); p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(8.5, 8, 15.5, 8)); g.draw(new Line2D.Double(8.5, 11.5, 15.5, 11.5));
            }
            case "alert" -> {
                Path2D p = new Path2D.Double(); p.moveTo(12, 3.5); p.lineTo(21, 19.5); p.lineTo(3, 19.5); p.closePath(); g.draw(p);
                g.draw(new Line2D.Double(12, 9.5, 12, 14)); g.fill(new Ellipse2D.Double(11, 15.7, 2, 2));
            }
            case "plus" -> { g.draw(new Line2D.Double(12, 5, 12, 19)); g.draw(new Line2D.Double(5, 12, 19, 12)); }
            default -> g.draw(new Ellipse2D.Double(4, 4, 16, 16));
        }
        g.dispose();
    }
}
