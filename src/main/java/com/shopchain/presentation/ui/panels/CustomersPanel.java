package com.shopchain.presentation.ui.panels;

import com.shopchain.application.dto.CustomerDto;
import com.shopchain.presentation.controller.CustomerController;
import com.shopchain.presentation.ui.components.Badge;
import com.shopchain.presentation.ui.components.ModernTextField;
import com.shopchain.presentation.ui.dialogs.FormDialog;
import com.shopchain.presentation.ui.util.Parse;
import java.util.List;
import javax.swing.SwingUtilities;

public class CustomersPanel extends CrudPanel<CustomerDto> {
    private final CustomerController ctl;

    public CustomersPanel(CustomerController ctl) {
        super("Клиенттер", "Адалдық бағдарламасы: ұпай жинаған сайын жеңілдік артады",
                new String[]{"Аты-жөні", "Телефон", "Карта №", "Ұпай", "Деңгей"},
                c -> new Object[]{c.fullName(), c.phone(), c.cardNumber(), c.points(), new Badge(c.tier(), kind(c.tier()))},
                "Клиент қосу");
        this.ctl = ctl;
    }
    private static Badge.Kind kind(String tier) {
        return switch (tier) { case "Алтын" -> Badge.Kind.AMBER; case "Күміс" -> Badge.Kind.BLUE; default -> Badge.Kind.GRAY; };
    }
    @Override protected List<CustomerDto> load() throws Exception { return ctl.list(); }
    @Override protected void onAdd() { form(null); }
    @Override protected void onEdit(CustomerDto c) { form(c); }
    @Override protected void remove(CustomerDto c) throws Exception { ctl.delete(c.id()); }
    @Override protected String deleteQuestion(CustomerDto c) { return "«" + c.fullName() + "» клиентін жою керек пе?"; }

    private void form(CustomerDto c) {
        FormDialog d = new FormDialog(SwingUtilities.getWindowAncestor(this), c == null ? "Жаңа клиент" : "Клиентті өзгерту",
                "Адалдық картасының деректері", 500);
        var name = d.add("Аты-жөні", new ModernTextField("Тегі Аты"));
        var phone = new ModernTextField("+7 ...");
        var card = new ModernTextField("SC-100001");
        d.addPair("Телефон", phone, "Карта нөмірі", card);
        var points = d.add("Ұпай", new ModernTextField("0"));
        points.setText("0");
        if (c != null) { name.setText(c.fullName()); phone.setText(c.phone()); card.setText(c.cardNumber()); points.setText(String.valueOf(c.points())); }
        boolean ok = d.open(() -> {
            CustomerDto dto = new CustomerDto(c == null ? null : c.id(), name.getText().trim(), phone.getText().trim(),
                    card.getText().trim(), Parse.integer(points.getText(), "Ұпай"), null);
            return () -> ctl.save(dto);
        });
        saved(ok, "Клиент сақталды");
    }
}
