package com.shopchain.presentation.ui.util;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.SwingUtilities;

/** Observer паттерні: деректер өзгергенде (мысалы, сатылым болғанда) экрандар жаңарады. */
public final class AppEvents {
    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
    private AppEvents() { }

    public static void onDataChanged(Runnable r) { LISTENERS.add(r); }
    public static void clear() { LISTENERS.clear(); }
    public static void fireDataChanged() { SwingUtilities.invokeLater(() -> LISTENERS.forEach(Runnable::run)); }
}
