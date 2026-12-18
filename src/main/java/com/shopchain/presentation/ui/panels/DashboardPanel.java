package com.shopchain.presentation.ui.panels;

import com.shopchain.application.dto.DashboardDto;
import com.shopchain.application.dto.SaleDto;
import com.shopchain.application.dto.StockDto;
import com.shopchain.presentation.controller.DashboardController;
import com.shopchain.presentation.ui.components.*;
import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.AsyncRunner;
import com.shopchain.presentation.ui.util.Fmt;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Басқару тақтасы: көрсеткіштер, диаграммалар, соңғы сатылымдар және қалдық ескертулері. */
public class DashboardPanel extends JPanel implements Reloadable {
    private static final String[] MONTHS = {"қаңтар", "ақпан", "наурыз", "сәуір", "мамыр", "маусым", "шілде", "тамыз", "қыркүйек", "қазан", "қараша", "желтоқсан"};
    private static final String[] DAYS = {"Дүйсенбі", "Сейсенбі", "Сәрсенбі", "Бейсенбі", "Жұма", "Сенбі", "Жексенбі"};

    private final DashboardController ctl;
    private final StatCard revenue = new StatCard("ЖАЛПЫ ТҮСІМ", "money", Theme.PRIMARY);
    private final StatCard sales = new StatCard("САТЫЛЫМ САНЫ", "receipt", Theme.INFO);
    private final StatCard customers = new StatCard("КЛИЕНТТЕР", "users", Theme.SUCCESS);
    private final StatCard low = new StatCard("ҚАЛДЫҒЫ АЗ ТАУАР", "alert", Theme.WARNING);
    private final BarChart bar = new BarChart();
    private final DonutChart donut = new DonutChart();
    private final RankBars rank = new RankBars();
    private final JPanel recent = column(), lowList = column();
    private ScheduledFuture<?> job;

    public DashboardPanel(DashboardController ctl) {
        super(new BorderLayout());
        this.ctl = ctl;
        setBackground(Theme.BG);

        JPanel content = new WidthTrackingPanel(new BorderLayout());
        content.setBackground(Theme.BG);
        content.setBorder(new EmptyBorder(26, 30, 26, 30));
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        content.add(rows, BorderLayout.NORTH);

        LocalDate d = LocalDate.now();
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Басқару тақтасы");
        t.setFont(Theme.font(26, Font.BOLD));
        t.setForeground(Theme.TEXT);
        JLabel s = new JLabel(DAYS[d.getDayOfWeek().getValue() - 1] + ", " + d.getDayOfMonth() + " " + MONTHS[d.getMonthValue() - 1] + " " + d.getYear() + " · желі бойынша жалпы көрініс");
        s.setFont(Theme.font(13.5f, Font.PLAIN));
        s.setForeground(Theme.MUTED);
        s.setBorder(new EmptyBorder(4, 0, 0, 0));
        titles.add(t); titles.add(s);
        ModernButton refresh = new ModernButton("Жаңарту", ModernButton.Kind.SECONDARY);
        refresh.addActionListener(e -> reload());
        JPanel refreshBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        refreshBox.setOpaque(false);
        refreshBox.add(refresh);
        head.add(titles, BorderLayout.WEST);
        head.add(refreshBox, BorderLayout.EAST);
        rows.add(fixed(head, 56));
        rows.add(Box.createVerticalStrut(20));

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(revenue); stats.add(sales); stats.add(customers); stats.add(low);
        rows.add(fixed(stats, 102));
        rows.add(Box.createVerticalStrut(16));

        JPanel mid = new JPanel(new GridBagLayout());
        mid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH; g.weighty = 1;
        g.gridx = 0; g.weightx = 2; g.insets = new Insets(0, 0, 0, 8);
        mid.add(card("Соңғы 14 күндегі түсім", "Бағанның үстіне тінтуірді апарыңыз", bar), g);
        g.gridx = 1; g.weightx = 1; g.insets = new Insets(0, 8, 0, 0);
        mid.add(card("Филиалдар үлесі", "Түсім бойынша", donut), g);
        rows.add(fixed(mid, 336));
        rows.add(Box.createVerticalStrut(16));

        JPanel bottom = new JPanel(new GridLayout(1, 3, 16, 0));
        bottom.setOpaque(false);
        bottom.add(card("Үздік тауарлар", "Сатылған саны бойынша", rank));
        bottom.add(card("Соңғы сатылымдар", "Жаңа чектер", recent));
        bottom.add(card("Қойма ескертулері", "Минималды деңгейден төмен", lowList));
        rows.add(fixed(bottom, 336));

        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getViewport().setBackground(Theme.BG);
        add(sp, BorderLayout.CENTER);

        job = AsyncRunner.scheduler().scheduleAtFixedRate(() -> SwingUtilities.invokeLater(this::reload), 30, 30, TimeUnit.SECONDS);
    }

    public void stop() { if (job != null) job.cancel(false); }

    /** Айналдыру панелінің енін қуалайтын панель: көлденең жылжыту қажет болмайды. */
    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel(LayoutManager lm) { super(lm); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static JPanel fixed(JComponent c, int height) {
        c.setPreferredSize(new Dimension(100, height));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return (c instanceof JPanel p) ? p : null;
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private JPanel card(String title, String sub, JComponent c) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(0, 12)).padded(18, 20, 16, 20);
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(15.5f, Font.BOLD));
        t.setForeground(Theme.TEXT);
        JLabel s = new JLabel(sub);
        s.setFont(Theme.font(12, Font.PLAIN));
        s.setForeground(Theme.MUTED);
        head.add(t); head.add(s);
        p.add(head, BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    @Override public void reload() {
        AsyncRunner.run(ctl::load, snap -> {
            DashboardDto d = snap.stats();
            revenue.set(Fmt.money(d.totalRevenue()), "Бүгін: " + Fmt.money(d.todayRevenue()));
            sales.set(String.valueOf(d.salesCount()), "Орташа чек: " + Fmt.money(d.averageCheck()));
            customers.set(String.valueOf(d.customersCount()), "Адалдық картасы бар");
            low.set(String.valueOf(d.lowStockCount()), d.lowStockCount() == 0 ? "Бәрі жақсы" : "Тауар толтыруды қажет етеді");
            bar.setData(d.dailyRevenue());
            donut.setData(d.revenueByBranch());
            rank.setData(d.topProducts());
            fillRecent(snap.recentSales());
            fillLow(snap.lowStock());
        }, e -> { });
    }

    private void fillRecent(List<SaleDto> sales) {
        recent.removeAll();
        for (SaleDto s : sales.subList(0, Math.min(5, sales.size())))
            recent.add(row(s.customerName(), s.branchName() + " · " + s.dateTime().format(Fmt.DATE_TIME), Fmt.money(s.total()), Theme.TEXT));
        recent.revalidate(); recent.repaint();
    }

    private void fillLow(List<StockDto> items) {
        lowList.removeAll();
        items.stream().sorted(java.util.Comparator.comparingInt(StockDto::quantity)).limit(6).forEach(s ->
                lowList.add(row(s.productName(), s.branchName(), s.quantity() == 0 ? "Таусылды" : s.quantity() + " дана",
                        s.quantity() == 0 ? Theme.DANGER : Theme.WARNING)));
        if (items.isEmpty()) {
            JLabel ok = new JLabel("Барлық тауар жеткілікті");
            ok.setForeground(Theme.SUCCESS);
            ok.setFont(Theme.font(13.5f, Font.BOLD));
            lowList.add(ok);
        }
        lowList.revalidate(); lowList.repaint();
    }

    private JPanel row(String title, String sub, String right, Color rightColor) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(8, 0, 8, 0)));
        JPanel l = new JPanel();
        l.setOpaque(false);
        l.setLayout(new BoxLayout(l, BoxLayout.Y_AXIS));
        JLabel a = new JLabel(title);
        a.setFont(Theme.font(13.5f, Font.BOLD));
        a.setForeground(Theme.TEXT);
        JLabel b = new JLabel(sub);
        b.setFont(Theme.font(11.5f, Font.PLAIN));
        b.setForeground(Theme.MUTED);
        l.add(a); l.add(b);
        JLabel r = new JLabel(right);
        r.setFont(Theme.font(13.5f, Font.BOLD));
        r.setForeground(rightColor);
        p.add(l, BorderLayout.CENTER);
        p.add(r, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        return p;
    }
}
