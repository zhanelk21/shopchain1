package com.shopchain.presentation.ui.panels;

import com.shopchain.application.dto.StockDto;
import com.shopchain.presentation.controller.BranchController;
import com.shopchain.presentation.controller.ProductController;
import com.shopchain.presentation.controller.StockController;
import com.shopchain.presentation.ui.components.Badge;
import com.shopchain.presentation.ui.components.ModernComboBox;
import com.shopchain.presentation.ui.components.ModernTextField;
import com.shopchain.presentation.ui.dialogs.Dialogs;
import com.shopchain.presentation.ui.dialogs.FormDialog;
import com.shopchain.presentation.ui.util.AsyncRunner;
import com.shopchain.presentation.ui.util.Item;
import com.shopchain.presentation.ui.util.Parse;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class StockPanel extends CrudPanel<StockDto> {
    private final StockController ctl;
    private final BranchController branches;
    private final ProductController products;

    public StockPanel(StockController ctl, BranchController branches, ProductController products) {
        super("Қойма", "Филиалдар бойынша тауар қалдықтары және минималды деңгей",
                new String[]{"Филиал", "Тауар", "Қалдық", "Минимум", "Күйі"},
                s -> new Object[]{s.branchName(), s.productName(), s.quantity(), s.minLevel(), status(s)},
                "Тауар қабылдау");
        this.ctl = ctl; this.branches = branches; this.products = products;
    }
    private static Badge status(StockDto s) {
        if (s.quantity() == 0) return new Badge("Таусылды", Badge.Kind.RED);
        return s.low() ? new Badge("Аз қалды", Badge.Kind.AMBER) : new Badge("Жеткілікті", Badge.Kind.GREEN);
    }
    @Override protected List<StockDto> load() throws Exception { return ctl.list(); }
    @Override protected boolean canDelete() { return false; }
    @Override protected String editLabel() { return "Қалдықты түзету"; }

    @Override protected void onAdd() {
        AsyncRunner.run(() -> List.of(branches.names(), products.names()),
                lists -> receiveForm(lists.get(0), lists.get(1)), ex -> Dialogs.error(this, ex.getMessage()));
    }

    private void receiveForm(Map<Long, String> bn, Map<Long, String> pn) {
        FormDialog d = new FormDialog(SwingUtilities.getWindowAncestor(this), "Тауар қабылдау",
                "Таңдалған филиалдың қоймасына кіріс", 500);
        var branch = new ModernComboBox<Item>();
        bn.forEach((id, n) -> branch.addItem(new Item(id, n)));
        var product = new ModernComboBox<Item>();
        pn.forEach((id, n) -> product.addItem(new Item(id, n)));
        d.add("Филиал", branch);
        d.add("Тауар", product);
        var amount = d.add("Саны", new ModernTextField("0"));
        boolean ok = d.open(() -> {
            long b = Parse.selected(branch, "Филиал").id(), p = Parse.selected(product, "Тауар").id();
            int a = Parse.integer(amount.getText(), "Саны");
            return () -> ctl.receive(b, p, a);
        });
        saved(ok, "Тауар қабылданды");
    }

    @Override protected void onEdit(StockDto s) {
        FormDialog d = new FormDialog(SwingUtilities.getWindowAncestor(this), "Қалдықты түзету",
                s.productName() + " · " + s.branchName(), 460);
        var qty = new ModernTextField("0");
        var min = new ModernTextField("0");
        qty.setText(String.valueOf(s.quantity()));
        min.setText(String.valueOf(s.minLevel()));
        d.addPair("Қалдық", qty, "Минималды деңгей", min);
        boolean ok = d.open(() -> {
            int q = Parse.integer(qty.getText(), "Қалдық"), m = Parse.integer(min.getText(), "Минимум");
            return () -> ctl.setLevels(s.branchId(), s.productId(), q, m);
        });
        saved(ok, "Қалдық жаңартылды");
    }
}
