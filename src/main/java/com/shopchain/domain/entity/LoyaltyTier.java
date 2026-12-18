package com.shopchain.domain.entity;

import java.math.BigDecimal;

/** Адалдық деңгейі: ұпай санына қарай жеңілдік беріледі. */
public enum LoyaltyTier {
    STANDARD("Стандарт", 0, 0), SILVER("Күміс", 1000, 3), GOLD("Алтын", 5000, 7);

    private final String title;
    private final int minPoints;
    private final int percent;

    LoyaltyTier(String title, int minPoints, int percent) {
        this.title = title; this.minPoints = minPoints; this.percent = percent;
    }
    public String title() { return title; }
    public BigDecimal rate() { return BigDecimal.valueOf(percent).movePointLeft(2); }

    public static LoyaltyTier forPoints(int points) {
        LoyaltyTier result = STANDARD;
        for (LoyaltyTier t : values()) if (points >= t.minPoints) result = t;
        return result;
    }
}
