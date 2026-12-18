package com.shopchain.presentation.ui.panels;

import com.shopchain.application.dto.ProductDto;
import com.shopchain.domain.entity.ProductType;
import com.shopchain.presentation.controller.ProductController;
import com.shopchain.presentation.ui.components.Badge;
import com.shopchain.presentation.ui.components.ModernComboBox;
import com.shopchain.presentation.ui.components.ModernTextField;
import com.shopchain.presentation.ui.dialogs.FormDialog;
import com.shopchain.presentation.ui.util.Parse;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class ProductsPanel extends CrudPanel<ProductDto> {
    private final ProductController ctl;

    public ProductsPanel(ProductController ctl) {
        super("Тауарлар", "Каталог: азық-түлік, электроника және киім",
                new String[]{"SKU", "Атауы", "Санаты", "Бағасы", "Қазіргі баға", "Сипаттама"},
                p -> new Object[]{p.sku(), p.name(), new Badge(p.type().title(), kind(p.type())), p.price(), p.currentPrice(), p.description()},
                "Тауар қосу");
        this.ctl = ctl;
    }
    static Badge.Kind kind(ProductType t) {
        return switch (t) { case FOOD -> Badge.Kind.GREEN; case ELECTRONICS -> Badge.Kind.BLUE; case CLOTHING -> Badge.Kind.PURPLE; };
    }
    private static String hint(ProductType t) {
        return switch (t) {
            case FOOD -> "Жарамдылық мерзімі (ГГГГ-АА-КК)";
            case ELECTRONICS -> "Кепілдік мерзімі (ай)";
            case CLOTHING -> "Өлшемі";
        };
    }
    @Override protected List<ProductDto> load() throws Exception { return ctl.list(); }
    @Override protected void onAdd() { form(null); }
    @Override protected void onEdit(ProductDto p) { form(p); }
    @Override protected void remove(ProductDto p) throws Exception { ctl.delete(p.id()); }
    @Override protected String deleteQuestion(ProductDto p) { return "«" + p.name() + "» тауарын жою керек пе? Қоймадағы қалдығы да жойылады."; }

    private void form(ProductDto p) {
        FormDialog d = new FormDialog(SwingUtilities.getWindowAncestor(this), p == null ? "Жаңа тауар" : "Тауарды өзгерту",
                "Санатқа қарай қосымша өріс өзгереді", 520);
        var sku = new ModernTextField("FD-001");
        var type = new ModernComboBox<>(ProductType.values());
        d.addPair("SKU", sku, "Санаты", type);
        var name = d.add("Атауы", new ModernTextField("Тауар атауы"));
        var price = new ModernTextField("0");
        var extraLabel = new JLabel(hint(ProductType.FOOD));
        var extra = new ModernTextField("");
        d.addPair("Бағасы, ₸", price, "", new javax.swing.JPanel());
        d.add(extraLabel, extra);
        type.addActionListener(e -> extraLabel.setText(hint((ProductType) type.getSelectedItem())));
        if (p != null) {
            sku.setText(p.sku()); name.setText(p.name()); type.setSelectedItem(p.type());
            price.setText(p.price().stripTrailingZeros().toPlainString()); extra.setText(p.extra());
            extraLabel.setText(hint(p.type()));
        }
        boolean ok = d.open(() -> {
            ProductDto dto = new ProductDto(p == null ? null : p.id(), sku.getText().trim(), name.getText().trim(),
                    (ProductType) type.getSelectedItem(), Parse.decimal(price.getText(), "Бағасы"), null, extra.getText().trim(), null);
            return () -> ctl.save(dto);
        });
        saved(ok, "Тауар сақталды");
    }
}
