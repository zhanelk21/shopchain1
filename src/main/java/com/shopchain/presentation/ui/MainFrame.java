package com.shopchain.presentation.ui;

import com.shopchain.AppContext;
import com.shopchain.presentation.ui.components.NavItem;
import com.shopchain.presentation.ui.panels.*;
import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.AppEvents;
import com.shopchain.presentation.ui.util.Icons;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JComponent> screens = new LinkedHashMap<>();
    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    private final DashboardPanel dashboard;
    private String current;

    public MainFrame(AppContext ctx, Runnable toggleTheme) {
        super("ShopChain — Дүкендер желісін басқару жүйесі");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setSize(1380, 880);
        setLocationRelativeTo(null);
        setIconImage(appIcon());

        dashboard = new DashboardPanel(ctx.dashboard);
        content.setBackground(Theme.BG);
        screens.put("dashboard", dashboard);
        screens.put("sales", new SalesPanel(ctx.sales, ctx.branches, ctx.employees, ctx.customers, ctx.products, ctx.stock));
        screens.put("products", new ProductsPanel(ctx.products));
        screens.put("stock", new StockPanel(ctx.stock, ctx.branches, ctx.products));
        screens.put("branches", new BranchesPanel(ctx.branches));
        screens.put("employees", new EmployeesPanel(ctx.employees, ctx.branches));
        screens.put("customers", new CustomersPanel(ctx.customers));
        screens.forEach(content::add);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 16, 18, 16));
        sidebar.setPreferredSize(new Dimension(252, 100));
        sidebar.add(logo());
        sidebar.add(Box.createVerticalStrut(28));
        sidebar.add(section("БАСҚАРУ"));
        nav(sidebar, "dashboard", "dashboard", "Басқару тақтасы");
        nav(sidebar, "sales", "cart", "Сатылымдар");
        sidebar.add(Box.createVerticalStrut(14));
        sidebar.add(section("КАТАЛОГ ЖӘНЕ ҚОЙМА"));
        nav(sidebar, "products", "box", "Тауарлар");
        nav(sidebar, "stock", "layers", "Қойма");
        sidebar.add(Box.createVerticalStrut(14));
        sidebar.add(section("ЖЕЛІ"));
        nav(sidebar, "branches", "store", "Филиалдар");
        nav(sidebar, "employees", "badge", "Қызметкерлер");
        nav(sidebar, "customers", "users", "Клиенттер");
        sidebar.add(Box.createVerticalGlue());
        NavItem theme = new NavItem(Theme.dark ? "sun" : "moon", Theme.dark ? "Жарық тема" : "Қараңғы тема", toggleTheme);
        sidebar.add(theme);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(sidebar, BorderLayout.WEST);
        getContentPane().add(content, BorderLayout.CENTER);

        AppEvents.onDataChanged(() -> { dashboard.reload(); });
        select("dashboard");
    }

    private void nav(JPanel sidebar, String id, String icon, String label) {
        NavItem item = new NavItem(icon, label, () -> select(id));
        navItems.put(id, item);
        sidebar.add(item);
    }

    private JComponent section(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(10.5f, Font.BOLD));
        l.setForeground(Theme.alpha(Theme.SIDEBAR_TEXT, 150));
        l.setBorder(new EmptyBorder(0, 14, 8, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(l, BorderLayout.WEST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        return p;
    }

    private JComponent logo() {
        JComponent c = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Theme.c(0x6366F1), 44, 44, Theme.c(0x14B8A6)));
                g2.fillRoundRect(4, 0, 44, 44, 14, 14);
                Icons.paint(g2, "store", 14, 10, 24, Color.WHITE);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(19, Font.BOLD));
                g2.drawString("ShopChain", 60, 20);
                g2.setColor(Theme.SIDEBAR_TEXT);
                g2.setFont(Theme.font(11.5f, Font.PLAIN));
                g2.drawString("Дүкендер желісі", 60, 37);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(220, 48));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return c;
    }

    public void select(String id) {
        current = id;
        cards.show(content, id);
        navItems.forEach((k, v) -> v.setSelected(k.equals(id)));
        if (screens.get(id) instanceof Reloadable r) r.reload();
    }

    @Override public void dispose() {
        dashboard.stop();
        super.dispose();
    }

    private static Image appIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, Theme.c(0x6366F1), 64, 64, Theme.c(0x14B8A6)));
        g.fillRoundRect(0, 0, 64, 64, 20, 20);
        Icons.paint(g, "store", 14, 14, 36, Color.WHITE);
        g.dispose();
        return img;
    }
}
