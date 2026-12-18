package com.shopchain.presentation.ui.components;

import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.Fmt;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.*;

/** Заманауи көрінісі бар кесте: тұтас жолдар, белгілер (badge), форматталған сома мен күн. */
public class DataTable<T> extends JTable {
    private final RowModel model;
    private final TableRowSorter<RowModel> sorter;

    public DataTable(String[] columns, Function<T, Object[]> rowMapper) {
        model = new RowModel(columns, rowMapper);
        setModel(model);
        sorter = new TableRowSorter<>(model);
        setRowSorter(sorter);
        setRowHeight(48);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setOpaque(false);
        setSelectionBackground(Theme.PRIMARY_SOFT);
        setSelectionForeground(Theme.TEXT);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFont(Theme.font(13.5f, Font.PLAIN));
        setDefaultRenderer(Object.class, new CellRenderer());
        setDefaultRenderer(Comparable.class, new CellRenderer());
        JTableHeader h = getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 42));
        h.setDefaultRenderer(new HeaderRenderer());
        h.setOpaque(false);
        setBackground(Theme.SURFACE);
    }

    public void setItems(List<T> items) {
        model.setItems(items);
        fitColumns();
    }

    /** Баған енін мазмұнға қарай есептейді; артық орын пропорционалды бөлінеді. */
    private void fitColumns() {
        setAutoResizeMode(AUTO_RESIZE_ALL_COLUMNS);
        FontMetrics fm = getFontMetrics(getFont());
        for (int c = 0; c < getColumnCount(); c++) {
            int w = fm.stringWidth(String.valueOf(getColumnName(c))) + 40;
            for (int r = 0; r < Math.min(getRowCount(), 60); r++) {
                Object v = model.getValueAt(convertRowIndexToModel(r), c);
                String s = v instanceof Badge b ? b.text() + "      " : v instanceof BigDecimal d ? Fmt.money(d) + "  "
                        : v instanceof LocalDateTime t ? t.format(Fmt.DATE_TIME) : String.valueOf(v);
                w = Math.max(w, fm.stringWidth(s) + 34);
            }
            getColumnModel().getColumn(c).setPreferredWidth(Math.min(w, 420));
        }
    }
    public int count() { return model.items.size(); }

    public T selectedItem() {
        int r = getSelectedRow();
        return r < 0 ? null : model.items.get(convertRowIndexToModel(r));
    }
    public void filter(String text) {
        sorter.setRowFilter(text == null || text.isBlank() ? null
                : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text.trim())));
    }
    public int visibleCount() { return getRowCount(); }

    /** Кестені айналдыру панелімен бірге қайтарады. */
    public JScrollPane inScroll() {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        sp.setColumnHeaderView(getTableHeader());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    private final class RowModel extends AbstractTableModel {
        private final String[] columns;
        private final Function<T, Object[]> mapper;
        private List<T> items = new ArrayList<>();
        private List<Object[]> rows = new ArrayList<>();

        RowModel(String[] columns, Function<T, Object[]> mapper) { this.columns = columns; this.mapper = mapper; }
        void setItems(List<T> list) {
            items = new ArrayList<>(list);
            rows = new ArrayList<>();
            for (T t : items) rows.add(mapper.apply(t));
            fireTableDataChanged();
        }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int c) { return columns[c]; }
        @Override public Object getValueAt(int r, int c) { return rows.get(r)[c]; }
        @Override public Class<?> getColumnClass(int c) {
            for (Object[] row : rows) if (row[c] != null) return row[c] instanceof Comparable ? Comparable.class : Object.class;
            return Object.class;
        }
        @Override public boolean isCellEditable(int r, int c) { return false; }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(), false, false, r, c);
            l.setFont(Theme.font(11.5f, Font.BOLD));
            l.setForeground(Theme.MUTED);
            l.setBackground(Theme.SURFACE_ALT);
            l.setOpaque(true);
            l.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(1, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, 14, 0, 14)));
            Object sample = t.getRowCount() > 0 ? t.getValueAt(0, c) : null;
            l.setHorizontalAlignment(sample instanceof Number || sample instanceof BigDecimal ? RIGHT : LEFT);
            return l;
        }
    }

    private static final class CellRenderer extends DefaultTableCellRenderer {
        private final Pill pill = new Pill();

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            Color bg = sel ? Theme.PRIMARY_SOFT : Theme.SURFACE;
            if (v instanceof Badge b) { pill.set(b, bg); return pill; }
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, format(v), sel, false, r, c);
            l.setFont(Theme.font(13.5f, Font.PLAIN));
            l.setForeground(Theme.TEXT);
            l.setBackground(bg);
            l.setOpaque(true);
            l.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, 14, 0, 14)));
            l.setHorizontalAlignment(v instanceof Number || v instanceof BigDecimal ? RIGHT : LEFT);
            if (v instanceof BigDecimal) l.setFont(Theme.font(13.5f, Font.BOLD));
            return l;
        }
        private static String format(Object v) {
            if (v == null) return "";
            if (v instanceof BigDecimal d) return Fmt.money(d);
            if (v instanceof LocalDateTime t) return t.format(Fmt.DATE_TIME);
            return v.toString();
        }
    }

    private static final class Pill extends JPanel {
        private Badge badge;
        private Color rowBg = Color.WHITE;
        Pill() { setOpaque(true); }
        void set(Badge b, Color bg) { badge = b; rowBg = bg; setBackground(bg); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Theme.BORDER);
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            Font f = Theme.font(12, Font.BOLD);
            g2.setFont(f);
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(badge.text()) + 22, h = 26, x = 14, y = (getHeight() - h) / 2;
            Color c = badge.kind().color();
            g2.setColor(Theme.alpha(c, Theme.dark ? 50 : 36));
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(Theme.dark ? c.brighter() : c.darker());
            g2.drawString(badge.text(), x + 11, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
