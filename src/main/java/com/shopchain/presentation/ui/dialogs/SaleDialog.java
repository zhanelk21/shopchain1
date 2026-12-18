package com.shopchain.presentation.ui.dialogs;

import com.shopchain.application.dto.*;
import com.shopchain.domain.entity.PaymentMethod;
import com.shopchain.presentation.controller.SaleController;
import com.shopchain.presentation.ui.components.*;
import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.AppEvents;
import com.shopchain.presentation.ui.util.AsyncRunner;
import com.shopchain.presentation.ui.util.Fmt;
import com.shopchain.presentation.ui.util.Item;
import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Касса (POS) терезесі: тауар таңдау, себет, жеңілдік және төлем. */
public class SaleDialog extends ModernDialog {
    public record PosData(List<BranchDto> branches, List<EmployeeDto> cashiers, List<CustomerDto> customers,
                          List<ProductDto> products, List<StockDto> stock) { }

    private static final class StockView {
        final ProductDto product; final int qty;
        StockView(ProductDto p, int qty) { this.product = p; this.qty = qty; }
    }
    private static final class CartEntry {
        final ProductDto product; int qty; final int max;
        CartEntry(ProductDto p, int max) { this.product = p; this.max = max; qty = 1; }
        BigDecimal total() { return product.currentPrice().multiply(BigDecimal.valueOf(qty)); }
    }

    private final SaleController ctl;
    private final PosData data;
    private final ModernComboBox<Item> branch = new ModernComboBox<>(), cashier = new ModernComboBox<>(), customer = new ModernComboBox<>();
    private final ModernComboBox<PaymentMethod> payment = new ModernComboBox<>(PaymentMethod.values());
    private final DataTable<StockView> products = new DataTable<>(new String[]{"Тауар", "Бағасы", "Қалдық"},
            v -> new Object[]{v.product.name(), v.product.currentPrice(), v.qty});
    private final DataTable<CartEntry> cartTable = new DataTable<>(new String[]{"Тауар", "Саны", "Сомасы"},
            c -> new Object[]{c.product.name(), c.qty, c.total()});
    private final ModernTextField search = new ModernTextField("Тауарды іздеу…", 14);
    private final Map<Long, CartEntry> cart = new LinkedHashMap<>();
    private final JLabel discountLabel = new JLabel(" "), totalLabel = new JLabel(Fmt.money(BigDecimal.ZERO));
    private final ModernButton payBtn = new ModernButton("Төлеу", ModernButton.Kind.PRIMARY);
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal rate = BigDecimal.ZERO;

    public SaleDialog(Window owner, SaleController ctl, PosData data) {
        super(owner, "Жаңа сатылым", "Филиал мен кассирді таңдап, тауарларды себетке қосыңыз");
        this.ctl = ctl; this.data = data;
        data.branches().forEach(b -> branch.addItem(new Item(b.id(), b.name())));
        customer.addItem(new Item(null, "Қонақ (картасыз)"));
        data.customers().forEach(c -> customer.addItem(new Item(c.id(), c.fullName() + " · " + c.tier())));

        JPanel top = new JPanel(new GridLayout(1, 4, 12, 0));
        top.setBackground(Theme.SURFACE);
        top.add(labeled("Филиал", branch));
        top.add(labeled("Кассир", cashier));
        top.add(labeled("Клиент", customer));
        top.add(labeled("Төлем түрі", payment));

        JPanel left = card("Тауарлар", search, products);
        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cartButtons.setOpaque(false);
        cartButtons.add(ModernDialog.button("+", ModernButton.Kind.SECONDARY, () -> changeQty(1)));
        cartButtons.add(ModernDialog.button("−", ModernButton.Kind.SECONDARY, () -> changeQty(-1)));
        cartButtons.add(ModernDialog.button("Алып тастау", ModernButton.Kind.GHOST, this::removeSelected));
        JPanel right = card("Себет", cartButtons, cartTable);

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 0));
        center.setBackground(Theme.SURFACE);
        center.add(left);
        center.add(right);
        center.setPreferredSize(new Dimension(980, 400));
        center.setBorder(new EmptyBorder(14, 0, 0, 0));
        body.add(top, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);

        discountLabel.setFont(Theme.font(13, Font.PLAIN));
        discountLabel.setForeground(Theme.SUCCESS);
        totalLabel.setFont(Theme.font(24, Font.BOLD));
        totalLabel.setForeground(Theme.TEXT);
        JPanel sum = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        sum.setOpaque(false);
        sum.add(discountLabel);
        sum.add(totalLabel);
        footer.add(sum);
        footer.add(button("Бас тарту", ModernButton.Kind.SECONDARY, this::dispose));
        footer.add(payBtn);
        payBtn.addActionListener(e -> checkout());

        products.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && products.selectedItem() != null) addToCart(products.selectedItem());
            }
        });
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void c() { products.filter(search.getText()); }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { c(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { c(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { c(); }
        });
        branch.addActionListener(e -> onBranchChanged());
        customer.addActionListener(e -> recalc());
        onBranchChanged();
    }

    private JPanel labeled(String text, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Theme.SURFACE);
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(12.5f, Font.BOLD));
        l.setForeground(Theme.MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private JPanel card(String title, JComponent tool, DataTable<?> table) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(0, 8), 14).padded(12, 12, 8, 12);
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(15, Font.BOLD));
        t.setForeground(Theme.TEXT);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(t, BorderLayout.WEST);
        head.add(tool, BorderLayout.EAST);
        table.setRowHeight(40);
        p.add(head, BorderLayout.NORTH);
        p.add(table.inScroll(), BorderLayout.CENTER);
        return p;
    }

    private long branchId() { Item i = (Item) branch.getSelectedItem(); return i == null ? -1 : i.id(); }

    private void onBranchChanged() {
        long b = branchId();
        cashier.removeAllItems();
        data.cashiers().stream().filter(e -> e.branchId() == b).forEach(e -> cashier.addItem(new Item(e.id(), e.fullName())));
        Map<Long, Integer> qty = new HashMap<>();
        data.stock().stream().filter(s -> s.branchId() == b).forEach(s -> qty.put(s.productId(), s.quantity()));
        List<StockView> views = new ArrayList<>();
        for (ProductDto p : data.products()) views.add(new StockView(p, qty.getOrDefault(p.id(), 0)));
        products.setItems(views);
        cart.clear();
        refreshCart();
    }

    private void addToCart(StockView v) {
        CartEntry e = cart.get(v.product.id());
        if (v.qty <= 0 || (e != null && e.qty >= v.qty)) { Toast.show(getRootPane(), "Қоймада жеткілікті қалдық жоқ", false); return; }
        if (e == null) cart.put(v.product.id(), new CartEntry(v.product, v.qty)); else e.qty++;
        refreshCart();
    }
    private void changeQty(int delta) {
        CartEntry e = cartTable.selectedItem();
        if (e == null) return;
        if (delta > 0 && e.qty >= e.max) { Toast.show(getRootPane(), "Қалдық: " + e.max, false); return; }
        e.qty += delta;
        if (e.qty <= 0) cart.remove(e.product.id());
        refreshCart();
    }
    private void removeSelected() {
        CartEntry e = cartTable.selectedItem();
        if (e != null) { cart.remove(e.product.id()); refreshCart(); }
    }
    private void refreshCart() {
        CartEntry sel = cartTable.selectedItem();
        cartTable.setItems(new ArrayList<>(cart.values()));
        if (sel != null) for (int i = 0; i < cartTable.getRowCount(); i++)
            if (cartTable.getModel().getValueAt(cartTable.convertRowIndexToModel(i), 0).equals(sel.product.name())) { cartTable.setRowSelectionInterval(i, i); break; }
        recalc();
    }

    private void recalc() {
        subtotal = cart.values().stream().map(CartEntry::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        rate = BigDecimal.ZERO;
        updateTotals();
        Item c = (Item) customer.getSelectedItem();
        BigDecimal snapshot = subtotal;
        AsyncRunner.run(() -> ctl.discountRate(c == null ? null : c.id(), snapshot),
                r -> { if (snapshot.equals(subtotal)) { rate = r; updateTotals(); } }, ex -> { });
    }
    private void updateTotals() {
        BigDecimal disc = subtotal.multiply(rate).setScale(0, java.math.RoundingMode.HALF_UP);
        discountLabel.setText(rate.signum() > 0 ? "Жеңілдік " + Fmt.percent(rate) + ": −" + Fmt.money(disc) : " ");
        totalLabel.setText(Fmt.money(subtotal.subtract(disc)));
        payBtn.setEnabled(!cart.isEmpty());
    }

    private void checkout() {
        Item c = (Item) customer.getSelectedItem(), cash = (Item) cashier.getSelectedItem();
        if (cash == null) { Dialogs.error(this, "Бұл филиалда кассир жоқ. Алдымен қызметкер қосыңыз."); return; }
        List<CartLine> lines = cart.values().stream().map(e -> new CartLine(e.product.id(), e.qty)).toList();
        CheckoutRequest req = new CheckoutRequest(branchId(), cash.id(), c == null ? null : c.id(),
                (PaymentMethod) payment.getSelectedItem(), lines);
        payBtn.setEnabled(false);
        Window owner = getOwner();
        AsyncRunner.run(() -> ctl.checkout(req), sale -> {
            AppEvents.fireDataChanged();
            dispose();
            Toast.show(owner instanceof RootPaneContainer r ? r.getRootPane() : owner, "Сатылым сәтті аяқталды", true);
            new ReceiptDialog(owner, sale).showCentered();
        }, ex -> { payBtn.setEnabled(true); Dialogs.error(this, String.valueOf(ex.getMessage())); });
    }
}
