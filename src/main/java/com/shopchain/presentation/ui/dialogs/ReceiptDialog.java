package com.shopchain.presentation.ui.dialogs;

import com.shopchain.application.dto.ItemDto;
import com.shopchain.application.dto.SaleDto;
import com.shopchain.presentation.ui.components.ModernButton;
import com.shopchain.presentation.ui.theme.Theme;
import com.shopchain.presentation.ui.util.Fmt;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Сатылым чегін көрсететін диалог. */
public class ReceiptDialog extends ModernDialog {
    public ReceiptDialog(Window owner, SaleDto s) {
        super(owner, "Чек № " + s.id(), s.dateTime().format(Fmt.DATE_TIME) + " · " + s.branchName());
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Theme.SURFACE);
        list.add(row("Кассир", s.employeeName(), false));
        list.add(row("Клиент", s.customerName(), false));
        list.add(row("Төлем түрі", s.payment().title(), false));
        list.add(divider());
        for (ItemDto i : s.items())
            list.add(row(i.productName() + "  ×" + i.quantity(), Fmt.money(i.total()), false));
        list.add(divider());
        list.add(row("Аралық сома", Fmt.money(s.subtotal()), false));
        if (s.discountRate().signum() > 0)
            list.add(row("Жеңілдік " + Fmt.percent(s.discountRate()), "−" + Fmt.money(s.subtotal().subtract(s.total())), false));
        JPanel total = row("Барлығы", Fmt.money(s.total()), true);
        total.setBorder(new EmptyBorder(10, 0, 4, 0));
        list.add(total);
        list.setPreferredSize(new Dimension(420, list.getPreferredSize().height));
        body.add(list, BorderLayout.CENTER);
        footer.add(button("Жабу", ModernButton.Kind.PRIMARY, this::dispose));
    }

    private static JPanel row(String l, String r, boolean big) {
        JPanel p = new JPanel(new BorderLayout(20, 0));
        p.setBackground(Theme.SURFACE);
        p.setBorder(new EmptyBorder(6, 0, 6, 0));
        JLabel a = new JLabel(l), b = new JLabel(r);
        a.setFont(Theme.font(big ? 17 : 14, big ? Font.BOLD : Font.PLAIN));
        b.setFont(Theme.font(big ? 22 : 14, Font.BOLD));
        a.setForeground(big ? Theme.TEXT : Theme.MUTED);
        b.setForeground(big ? Theme.PRIMARY : Theme.TEXT);
        p.add(a, BorderLayout.WEST);
        p.add(b, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height + 6));
        return p;
    }
    private static JComponent divider() {
        JPanel d = new JPanel();
        d.setBackground(Theme.SURFACE);
        d.setBorder(new MatteBorder(1, 0, 0, 0, Theme.BORDER));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        d.setPreferredSize(new Dimension(10, 8));
        return d;
    }
}
