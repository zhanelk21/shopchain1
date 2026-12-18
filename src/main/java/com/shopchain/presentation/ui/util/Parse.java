package com.shopchain.presentation.ui.util;

import java.math.BigDecimal;

public final class Parse {
    private Parse() { }

    public static BigDecimal decimal(String text, String field) throws Exception {
        try {
            return new BigDecimal(text.trim().replace(" ", "").replace('\u00A0', ' ').replace(" ", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new Exception("«" + field + "» өрісіне сан енгізіңіз");
        }
    }
    public static int integer(String text, String field) throws Exception {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new Exception("«" + field + "» өрісіне бүтін сан енгізіңіз");
        }
    }
    public static Item selected(javax.swing.JComboBox<Item> box, String field) throws Exception {
        Item i = (Item) box.getSelectedItem();
        if (i == null || i.id() == null) throw new Exception("«" + field + "» таңдаңыз");
        return i;
    }
}
