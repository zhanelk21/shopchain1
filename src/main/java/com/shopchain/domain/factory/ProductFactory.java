package com.shopchain.domain.factory;

import com.shopchain.domain.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Factory Method паттерні: тауар түріне қарай қажетті кластың объектісін жасайды. */
public final class ProductFactory {
    private ProductFactory() { }

    public static Product create(ProductType type, String sku, String name, BigDecimal price, String extra) {
        String value = extra == null ? "" : extra.trim();
        try {
            return switch (type) {
                case FOOD -> new GroceryProduct(sku, name, price, LocalDate.parse(value));
                case ELECTRONICS -> new ElectronicsProduct(sku, name, price, Integer.parseInt(value));
                case CLOTHING -> {
                    if (value.isEmpty()) throw new IllegalArgumentException("Киім өлшемін көрсетіңіз");
                    yield new ClothingProduct(sku, name, price, value);
                }
            };
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Жарамдылық мерзімі ГГГГ-АА-КК форматында болуы керек");
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Кепілдік мерзімі (ай) бүтін сан болуы керек");
        }
    }
}
