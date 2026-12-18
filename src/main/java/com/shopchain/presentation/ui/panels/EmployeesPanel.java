package com.shopchain.presentation.ui.panels;

import com.shopchain.application.dto.EmployeeDto;
import com.shopchain.domain.entity.EmployeeRole;
import com.shopchain.presentation.controller.BranchController;
import com.shopchain.presentation.controller.EmployeeController;
import com.shopchain.presentation.ui.components.Badge;
import com.shopchain.presentation.ui.components.ModernComboBox;
import com.shopchain.presentation.ui.components.ModernTextField;
import com.shopchain.presentation.ui.dialogs.Dialogs;
import com.shopchain.presentation.ui.dialogs.FormDialog;
import com.shopchain.presentation.ui.util.AsyncRunner;
import com.shopchain.presentation.ui.util.Fmt;
import com.shopchain.presentation.ui.util.Item;
import com.shopchain.presentation.ui.util.Parse;
import java.util.List;
import java.util.Map;
import javax.swing.SwingUtilities;

public class EmployeesPanel extends CrudPanel<EmployeeDto> {
    private final EmployeeController ctl;
    private final BranchController branches;

    public EmployeesPanel(EmployeeController ctl, BranchController branches) {
        super("Қызметкерлер", "Лауазымға қарай бонус пайызы әртүрлі есептеледі",
                new String[]{"Аты-жөні", "Лауазымы", "Филиал", "Телефон", "Негізгі жалақы", "Бонус"},
                e -> new Object[]{e.fullName(), new Badge(e.role().title(), kind(e.role())), e.branchName(), e.phone(),
                        e.baseSalary(), Fmt.percent(e.bonusRate())},
                "Қызметкер қосу");
        this.ctl = ctl;
        this.branches = branches;
    }
    private static Badge.Kind kind(EmployeeRole r) {
        return switch (r) { case MANAGER -> Badge.Kind.PURPLE; case CASHIER -> Badge.Kind.BLUE; case STOREKEEPER -> Badge.Kind.AMBER; };
    }
    @Override protected List<EmployeeDto> load() throws Exception { return ctl.list(); }
    @Override protected void onAdd() { openForm(null); }
    @Override protected void onEdit(EmployeeDto e) { openForm(e); }
    @Override protected void remove(EmployeeDto e) throws Exception { ctl.delete(e.id()); }
    @Override protected String deleteQuestion(EmployeeDto e) { return "«" + e.fullName() + "» қызметкерін жою керек пе?"; }

    private void openForm(EmployeeDto e) {
        AsyncRunner.run(branches::names, names -> form(e, names), ex -> Dialogs.error(this, ex.getMessage()));
    }

    private void form(EmployeeDto e, Map<Long, String> names) {
        FormDialog d = new FormDialog(SwingUtilities.getWindowAncestor(this), e == null ? "Жаңа қызметкер" : "Қызметкерді өзгерту",
                "Лауазым мен филиалды таңдаңыз", 520);
        var name = d.add("Аты-жөні", new ModernTextField("Тегі Аты"));
        var phone = new ModernTextField("+7 ...");
        var salary = new ModernTextField("0");
        d.addPair("Телефон", phone, "Негізгі жалақы, ₸", salary);
        var role = new ModernComboBox<>(EmployeeRole.values());
        var branch = new ModernComboBox<Item>();
        names.forEach((id, n) -> branch.addItem(new Item(id, n)));
        d.addPair("Лауазымы", role, "Филиал", branch);
        if (e != null) {
            name.setText(e.fullName()); phone.setText(e.phone()); salary.setText(e.baseSalary().stripTrailingZeros().toPlainString());
            role.setSelectedItem(e.role());
            for (int i = 0; i < branch.getItemCount(); i++) if (branch.getItemAt(i).id().equals(e.branchId())) branch.setSelectedIndex(i);
        }
        boolean ok = d.open(() -> {
            EmployeeDto dto = new EmployeeDto(e == null ? null : e.id(), name.getText().trim(), phone.getText().trim(),
                    (EmployeeRole) role.getSelectedItem(), Parse.selected(branch, "Филиал").id(), null,
                    Parse.decimal(salary.getText(), "Жалақы"), null);
            return () -> ctl.save(dto);
        });
        saved(ok, "Қызметкер сақталды");
    }
}
