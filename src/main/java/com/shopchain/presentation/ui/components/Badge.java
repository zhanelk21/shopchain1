package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import java.awt.Color;

/** Кестедегі түрлі-түсті белгі (pill). */
public record Badge(String text, Kind kind) implements Comparable<Badge> {
    public enum Kind {
        GREEN, AMBER, RED, BLUE, PURPLE, GRAY;
        public Color color() {
            return switch (this) {
                case GREEN -> Theme.SUCCESS; case AMBER -> Theme.WARNING; case RED -> Theme.DANGER;
                case BLUE -> Theme.INFO; case PURPLE -> Theme.c(0x8B5CF6); case GRAY -> Theme.MUTED;
            };
        }
    }
    @Override public int compareTo(Badge o) { return text.compareTo(o.text); }
    @Override public String toString() { return text; }
}
