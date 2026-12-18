package com.shopchain.presentation.ui.util;

import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/** Ауыр жұмысты (дерекқор) фон ағынында орындап, нәтижені Swing ағынында (EDT) қайтарады. */
public final class AsyncRunner {
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "shopchain-worker");
        t.setDaemon(true);
        return t;
    });
    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "shopchain-scheduler");
        t.setDaemon(true);
        return t;
    });
    private AsyncRunner() { }

    public static <T> void run(Callable<T> task, Consumer<T> onSuccess, Consumer<Exception> onError) {
        POOL.submit(() -> {
            try {
                T result = task.call();
                SwingUtilities.invokeLater(() -> onSuccess.accept(result));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> onError.accept(e));
            }
        });
    }
    public static ScheduledExecutorService scheduler() { return SCHEDULER; }
}
