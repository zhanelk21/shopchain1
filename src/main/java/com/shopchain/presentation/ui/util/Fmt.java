package com.shopchain.presentation.ui.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

public final class Fmt {
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private Fmt() { }

    public static String money(BigDecimal v) {
        long n = v.setScale(0, RoundingMode.HALF_UP).longValue();
        return String.format("%,d", n).replace(',', '\u00A0') + "\u00A0₸";
    }
    /** Диаграмма осьтері үшін қысқа форма: 1,2М / 350к. */
    public static String compact(double v) {
        if (v >= 1_000_000) return trim(v / 1_000_000) + "М";
        if (v >= 1_000) return trim(v / 1_000) + "к";
        return String.valueOf((long) v);
    }
    private static String trim(double d) { return d == Math.floor(d) ? String.valueOf((long) d) : String.format("%.1f", d).replace('.', ','); }
    public static String percent(BigDecimal rate) { return rate.movePointRight(2).stripTrailingZeros().toPlainString() + "%"; }
}
