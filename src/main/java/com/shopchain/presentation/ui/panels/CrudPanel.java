package com.shopchain.presentation.ui.panels;

import com.shopchain.presentation.ui.components.*;
import com.shopchain.presentation.ui.dialogs.Dialogs;
import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.AsyncRunner;
import java.awt.*;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Template Method: тақырып, іздеу, кесте, «қосу / өзгерту / жою» батырмалары бар жалпы экран. */
public abstract class CrudPanel<T> extends JPanel implements Reloadable {
    protected final DataTable<T> table;
    private final ModernTextField search = new ModernTextField("Іздеу…", 20);
    private final JLabel count = new JLabel();
    protected final ModernButton addBtn, editBtn, delBtn;

    protected CrudPanel(String title, String subtitle, String[] columns, Function<T, Object[]> mapper, String addLabel) {
        super(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(26, 30, 22, 30));
        table = new DataTable<>(columns, mapper);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(26, Font.BOLD));
        t.setForeground(Theme.TEXT);
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.font(13.5f, Font.PLAIN));
        s.setForeground(Theme.MUTED);
        s.setBorder(new EmptyBorder(4, 0, 0, 0));
        titles.add(t);
        titles.add(s);

        addBtn = new ModernButton("+  " + addLabel, ModernButton.Kind.PRIMARY);
        addBtn.addActionListener(e -> onAdd());
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        tools.setOpaque(false);
        tools.add(search);
        tools.add(addBtn);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(tools, BorderLayout.EAST);

        editBtn = new ModernButton(editLabel(), ModernButton.Kind.SECONDARY);
        delBtn = new ModernButton("Жою", ModernButton.Kind.DANGER);
        editBtn.addActionListener(e -> { T item = table.selectedItem(); if (item != null) onEdit(item); });
        delBtn.addActionListener(e -> delete());
        editBtn.setEnabled(false);
        delBtn.setEnabled(false);
        count.setFont(Theme.font(13, Font.PLAIN));
        count.setForeground(Theme.MUTED);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        if (canEdit()) actions.add(editBtn);
        if (canDelete()) actions.add(delBtn);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(10, 10, 4, 4));
        bar.add(count, BorderLayout.WEST);
        bar.add(actions, BorderLayout.EAST);

        RoundedPanel card = new RoundedPanel(new BorderLayout()).padded(6, 6, 2, 6);
        card.add(table.inScroll(), BorderLayout.CENTER);
        card.add(bar, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            boolean sel = table.selectedItem() != null;
            editBtn.setEnabled(sel);
            delBtn.setEnabled(sel);
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && canEdit()) { T item = table.selectedItem(); if (item != null) onEdit(item); }
            }
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            private void change() { table.filter(search.getText()); updateCount(); }
            @Override public void insertUpdate(DocumentEvent e) { change(); }
            @Override public void removeUpdate(DocumentEvent e) { change(); }
            @Override public void changedUpdate(DocumentEvent e) { change(); }
        });
    }

    protected abstract List<T> load() throws Exception;
    protected abstract void onAdd();
    protected void onEdit(T item) { }
    protected void remove(T item) throws Exception { }
    protected boolean canEdit() { return true; }
    protected boolean canDelete() { return true; }
    protected String editLabel() { return "Өзгерту"; }
    protected String deleteQuestion(T item) { return "Таңдалған жазбаны жою керек пе?"; }

    @Override public void reload() {
        new SwingWorker<List<T>, Void>() {
            @Override protected List<T> doInBackground() throws Exception { return load(); }
            @Override protected void done() {
                try {
                    table.setItems(get());
                    updateCount();
                } catch (Exception e) {
                    Throwable c = e.getCause() != null ? e.getCause() : e;
                    Dialogs.error(CrudPanel.this, String.valueOf(c.getMessage()));
                }
            }
        }.execute();
    }

    private void updateCount() {
        int shown = table.visibleCount(), all = table.count();
        count.setText(shown == all ? "Барлығы: " + all : "Көрсетілді: " + shown + " / " + all);
    }

    private void delete() {
        T item = table.selectedItem();
        if (item == null) return;
        if (!Dialogs.confirm(this, "Жоюды растаңыз", deleteQuestion(item), "Иә, жою")) return;
        AsyncRunner.run(() -> { remove(item); return Boolean.TRUE; },
                ok -> { Toast.show(this, "Жазба жойылды", true); reload(); },
                e -> Dialogs.error(this, String.valueOf(e.getMessage())));
    }

    /** Форма сәтті сақталғаннан кейін кестені жаңартады. */
    protected void saved(boolean ok, String message) {
        if (ok) { Toast.show(this, message, true); reload(); }
    }
}
