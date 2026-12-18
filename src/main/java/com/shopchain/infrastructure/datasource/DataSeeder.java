package com.shopchain.infrastructure.datasource;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/** Бірінші іске қосуда дерекқорды демонстрациялық деректермен толтырады. */
public final class DataSeeder {
    private final DatabaseConfig db;

    public DataSeeder(DatabaseConfig db) { this.db = db; }

    private record Prod(long id, BigDecimal price, String type) { }

    public void seedIfEmpty() throws SQLException {
        try (Connection c = db.getConnection()) {
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM branches")) {
                rs.next();
                if (rs.getInt(1) > 0) return;
            }
            c.setAutoCommit(false);
            seed(c);
            c.commit();
        }
    }

    private long ins(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            JdbcTemplate.bind(ps, p);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getLong(1) : -1; }
        }
    }

    private void seed(Connection c) throws SQLException {
        String bi = "INSERT INTO branches (name, city, address, phone) VALUES (?,?,?,?)";
        long[] branches = {
            ins(c, bi, "Алматы · Орталық", "Алматы", "Абай даңғылы, 52", "+7 727 355 10 20"),
            ins(c, bi, "Астана · Есіл", "Астана", "Мәңгілік Ел даңғылы, 24", "+7 7172 70 55 40"),
            ins(c, bi, "Шымкент · Нұрсәт", "Шымкент", "Тәуке хан даңғылы, 105", "+7 7252 53 11 90")};

        LocalDate today = LocalDate.now();
        String pi = "INSERT INTO products (sku, name, product_type, price, extra) VALUES (?,?,?,?,?)";
        Object[][] data = {
            {"FD-001", "Сүт «Қазақстан» 1 л", "FOOD", 520, today.plusDays(6).toString()},
            {"FD-002", "Нан «Дастархан»", "FOOD", 190, today.plusDays(1).toString()},
            {"FD-003", "Алма «Алматы Апорт» 1 кг", "FOOD", 890, today.plusDays(9).toString()},
            {"FD-004", "Ірімшік «Голландский» 200 г", "FOOD", 1850, today.plusDays(2).toString()},
            {"FD-005", "Шай «Ahmad Tea» 100 пакет", "FOOD", 2390, today.plusDays(300).toString()},
            {"EL-001", "Сымсыз құлақшын Aero Pro", "ELECTRONICS", 18990, "12"},
            {"EL-002", "Powerbank 10000 mAh", "ELECTRONICS", 8990, "12"},
            {"EL-003", "USB-C кабелі 1 м", "ELECTRONICS", 2490, "6"},
            {"EL-004", "Смарт-сағат Pulse 2", "ELECTRONICS", 27990, "24"},
            {"EL-005", "Bluetooth колонка Boom", "ELECTRONICS", 21990, "12"},
            {"CL-001", "Футболка мақта, M", "CLOTHING", 6990, "M"},
            {"CL-002", "Джинсы Slim, 32", "CLOTHING", 15990, "32"},
            {"CL-003", "Күртке қысқы, L", "CLOTHING", 39990, "L"},
            {"CL-004", "Кроссовка Runner, 42", "CLOTHING", 29990, "42"},
            {"CL-005", "Шарф жүн", "CLOTHING", 4990, "Бір өлшем"}};
        List<Prod> products = new ArrayList<>();
        for (Object[] r : data)
            products.add(new Prod(ins(c, pi, r[0], r[1], r[2], new BigDecimal(r[3].toString()), r[4]), new BigDecimal(r[3].toString()), (String) r[2]));

        String ei = "INSERT INTO employees (full_name, phone, emp_role, branch_id, base_salary) VALUES (?,?,?,?,?)";
        String[][] staff = {
            {"Әлия Нұрмаханова", "MANAGER", "0", "420000"}, {"Ерлан Сейітқалиев", "CASHIER", "0", "260000"}, {"Дана Бекова", "STOREKEEPER", "0", "240000"},
            {"Мұрат Жақсыбеков", "MANAGER", "1", "450000"}, {"Айгүл Оразбаева", "CASHIER", "1", "270000"}, {"Данияр Төлеуов", "STOREKEEPER", "1", "250000"},
            {"Сәуле Омарова", "MANAGER", "2", "400000"}, {"Нұрлан Қасымов", "CASHIER", "2", "250000"}, {"Томирис Әбілқайырқызы", "CASHIER", "2", "250000"}};
        Map<Integer, List<Long>> cashiers = new HashMap<>();
        int n = 0;
        for (String[] s : staff) {
            int b = Integer.parseInt(s[2]);
            long id = ins(c, ei, s[0], "+7 701 " + (100 + n) + " " + (20 + n) + " " + (30 + n), s[1], branches[b], new BigDecimal(s[3]));
            if (s[1].equals("CASHIER")) cashiers.computeIfAbsent(b, k -> new ArrayList<>()).add(id);
            n++;
        }

        String ci = "INSERT INTO customers (full_name, phone, card_number, points) VALUES (?,?,?,?)";
        String[] names = {"Айдос Мұратов", "Гүлнар Серікбаева", "Расул Ахметов", "Меруерт Қайратқызы", "Бауыржан Омаров", "Аружан Тәжібаева", "Ержан Нұрғалиев", "Мадина Сағындықова"};
        int[] points = {5600, 1450, 320, 6200, 80, 2100, 900, 1200};
        long[] customers = new long[names.length];
        for (int i = 0; i < names.length; i++)
            customers[i] = ins(c, ci, names[i], "+7 747 " + (200 + i * 7) + " 4" + i + " 1" + i, "SC-" + (100001 + i), points[i]);

        String si = "INSERT INTO stock (branch_id, product_id, quantity, min_level) VALUES (?,?,?,?)";
        Random rnd = new Random(7);
        for (long b : branches)
            for (Prod p : products)
                ins(c, si, b, p.id(), 25 + rnd.nextInt(120), p.type().equals("ELECTRONICS") ? 8 : 15);
        // бірнеше тауардың қалдығын аз етіп, ескерту көрсетеміз
        try (Statement st = c.createStatement()) {
            st.executeUpdate("UPDATE stock SET quantity = 4 WHERE branch_id = " + branches[0] + " AND product_id = " + products.get(5).id());
            st.executeUpdate("UPDATE stock SET quantity = 9 WHERE branch_id = " + branches[1] + " AND product_id = " + products.get(1).id());
            st.executeUpdate("UPDATE stock SET quantity = 0 WHERE branch_id = " + branches[2] + " AND product_id = " + products.get(12).id());
        }

        String sa = "INSERT INTO sales (branch_id, employee_id, customer_id, sale_date, payment, discount_rate) VALUES (?,?,?,?,?,?)";
        String it = "INSERT INTO sale_items (sale_id, product_id, product_name, quantity, unit_price) VALUES (?,?,?,?,?)";
        String[] pay = {"CASH", "CARD", "CARD", "TRANSFER"};
        double[] weight = {1.0, 0.8, 0.6};
        for (int i = 0; i < 150; i++) {
            int b = pickBranch(rnd, weight);
            List<Long> cs = cashiers.get(b);
            int cIdx = rnd.nextInt(10) < 6 ? rnd.nextInt(customers.length) : -1;
            BigDecimal rate = cIdx < 0 ? BigDecimal.ZERO : points[cIdx] >= 5000 ? new BigDecimal("0.07") : points[cIdx] >= 1000 ? new BigDecimal("0.03") : BigDecimal.ZERO;
            int daysAgo = (int) Math.min(29, Math.abs(rnd.nextGaussian() * 11));
            LocalDateTime when = LocalDateTime.now().minusDays(daysAgo).withHour(9 + rnd.nextInt(12)).withMinute(rnd.nextInt(60));
            if (when.isAfter(LocalDateTime.now())) when = LocalDateTime.now().minusMinutes(5 + rnd.nextInt(90));
            long saleId = ins(c, sa, branches[b], cs.get(rnd.nextInt(cs.size())), cIdx < 0 ? null : customers[cIdx], when, pay[rnd.nextInt(pay.length)], rate);
            Set<Integer> used = new HashSet<>();
            int lines = 1 + rnd.nextInt(4);
            for (int l = 0; l < lines; l++) {
                int pIdx = rnd.nextInt(products.size());
                if (!used.add(pIdx)) continue;
                Prod p = products.get(pIdx);
                ins(c, it, saleId, p.id(), String.valueOf(data[pIdx][1]), 1 + rnd.nextInt(3), p.price());
            }
        }
    }

    private int pickBranch(Random rnd, double[] w) {
        double r = rnd.nextDouble() * Arrays.stream(w).sum();
        for (int i = 0; i < w.length; i++) { r -= w[i]; if (r <= 0) return i; }
        return w.length - 1;
    }
}
