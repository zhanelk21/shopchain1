package com.shopchain.presentation.ui.panels;

import com.shopchain.application.dto.BranchDto;
import com.shopchain.presentation.controller.BranchController;
import com.shopchain.presentation.ui.components.ModernTextField;
import com.shopchain.presentation.ui.dialogs.FormDialog;
import java.util.List;
import javax.swing.SwingUtilities;

public class BranchesPanel extends CrudPanel<BranchDto> {
    private final BranchController ctl;

    public BranchesPanel(BranchController ctl) {
        super("Филиалдар", "Желідегі дүкендер, мекенжайлар және байланыс деректері",
                new String[]{"Атауы", "Қала", "Мекенжай", "Телефон"},
                b -> new Object[]{b.name(), b.city(), b.address(), b.phone()}, "Филиал қосу");
        this.ctl = ctl;
    }
    @Override protected List<BranchDto> load() throws Exception { return ctl.list(); }
    @Override protected void onAdd() { form(null); }
    @Override protected void onEdit(BranchDto b) { form(b); }
    @Override protected void remove(BranchDto b) throws Exception { ctl.delete(b.id()); }
    @Override protected String deleteQuestion(BranchDto b) { return "«" + b.name() + "» филиалын жою керек пе?"; }

    private void form(BranchDto b) {
        FormDialog d = new FormDialog(SwingUtilities.getWindowAncestor(this), b == null ? "Жаңа филиал" : "Филиалды өзгерту",
                "Дүкен туралы негізгі мәліметтер", 500);
        var name = d.add("Атауы", new ModernTextField("Мысалы: Алматы · Орталық"));
        var city = new ModernTextField("Қала");
        var phone = new ModernTextField("+7 ...");
        d.addPair("Қала", city, "Телефон", phone);
        var address = d.add("Мекенжайы", new ModernTextField("Көше, үй"));
        if (b != null) { name.setText(b.name()); city.setText(b.city()); phone.setText(b.phone()); address.setText(b.address()); }
        boolean ok = d.open(() -> {
            BranchDto dto = new BranchDto(b == null ? null : b.id(), name.getText().trim(), city.getText().trim(),
                    address.getText().trim(), phone.getText().trim());
            return () -> ctl.save(dto);
        });
        saved(ok, "Филиал сақталды");
    }
}
