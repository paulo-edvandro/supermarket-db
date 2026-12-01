package br.unifor.supermarket;

import java.util.LinkedHashMap;
import java.util.Map;

public enum Profile {
    SMALL(2, 10, 100, 5, 10, 50, 100),
    MEDIUM(10, 500, 10_000, 30, 200, 5_000, 10_000),
    FULL(10, 500, 100_000, 30, 200, 5_000, 1_000_000);

    public final int branches, employees, customers, categories, suppliers, products, sales;
    public static final int ITEMS_PER_SALE = 10;

    Profile(int branches, int employees, int customers, int categories,
            int suppliers, int products, int sales) {
        this.branches=branches; this.employees=employees; this.customers=customers;
        this.categories=categories; this.suppliers=suppliers; this.products=products; this.sales=sales;
    }
    public String database() { return "supermarket_av3_" + name().toLowerCase(java.util.Locale.ROOT); }
    public Map<String, Long> counts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("filial", (long) branches); counts.put("funcionario", (long) employees);
        counts.put("cliente", (long) customers); counts.put("categoria", (long) categories);
        counts.put("fornecedor", (long) suppliers); counts.put("produto", (long) products);
        counts.put("estoque", (long) products*branches); counts.put("venda", (long) sales);
        counts.put("item_venda", (long) sales*ITEMS_PER_SALE); counts.put("pagamento", (long) sales);
        return counts;
    }
}
