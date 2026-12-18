package com.shopchain.presentation.ui.theme;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;

/** Қолданбаның түс палитрасы мен қаріптері. Жарық және қараңғы тема қолдайды. */
public final class Theme {
    public static boolean dark;
    public static Color BG, SURFACE, SURFACE_ALT, TEXT, MUTED, BORDER, PRIMARY, PRIMARY_HOVER, PRIMARY_SOFT,
            SIDEBAR, SIDEBAR_TEXT, SIDEBAR_HOVER, SIDEBAR_ACTIVE;
    public static final Color DANGER = c(0xEF4444), SUCCESS = c(0x10B981), WARNING = c(0xF59E0B), INFO = c(0x0EA5E9);
    public static final Color[] CHART = {c(0x6366F1), c(0x14B8A6), c(0xF59E0B), c(0xEC4899), c(0x0EA5E9), c(0x8B5CF6)};
    private static String family;

    static { apply(false); }

    private Theme() { }

    public static Color c(int rgb) { return new Color(rgb); }
    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    public static void apply(boolean d) {
        dark = d;
        if (!d) {
            BG = c(0xF3F5FA); SURFACE = c(0xFFFFFF); SURFACE_ALT = c(0xF8FAFC); TEXT = c(0x0F172A); MUTED = c(0x64748B);
            BORDER = c(0xE2E8F0); PRIMARY = c(0x4F46E5); PRIMARY_HOVER = c(0x4338CA); PRIMARY_SOFT = c(0xEEF2FF);
            SIDEBAR = c(0x0F172A); SIDEBAR_TEXT = c(0xAAB6CC); SIDEBAR_HOVER = c(0x1B2740); SIDEBAR_ACTIVE = c(0x25305A);
        } else {
            BG = c(0x0B1120); SURFACE = c(0x131C31); SURFACE_ALT = c(0x1A2540); TEXT = c(0xE5E9F2); MUTED = c(0x8A97B1);
            BORDER = c(0x24304D); PRIMARY = c(0x7C83FF); PRIMARY_HOVER = c(0x9399FF); PRIMARY_SOFT = c(0x232C57);
            SIDEBAR = c(0x0A0F1D); SIDEBAR_TEXT = c(0x8A97B1); SIDEBAR_HOVER = c(0x151D33); SIDEBAR_ACTIVE = c(0x232C57);
        }
        UIManager.put("ToolTip.background", SURFACE);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", new LineBorder(BORDER));
    }

    public static Font font(float size, int style) {
        if (family == null) {
            List<String> available = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            family = Font.DIALOG;
            for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Noto Sans", "Open Sans", "DejaVu Sans"})
                if (available.contains(f)) { family = f; break; }
        }
        return new Font(family, style, 1).deriveFont(size);
    }
}
