package br.unifor.supermarket;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class DataGenerator {
    public record Item(int product, int quantity, BigDecimal price) {}
    public record Sale(int id, Integer customer, int employee, LocalDateTime date,
                       List<Item> items, BigDecimal total, String paymentMethod) {}
    private final Random random;
    private final Profile profile;
    public DataGenerator(Profile profile, long seed) { this.profile=profile; random=new Random(seed); }

    public static BigDecimal productPrice(int product) {
        return BigDecimal.valueOf(199L + (product * 137L % 30_000), 2);
    }

    public Sale sale(int id) {
        Integer customer=random.nextInt(5)==0 ? null : 1+random.nextInt(profile.customers);
        int employee=1+random.nextInt(profile.employees);
        LocalDateTime date=LocalDateTime.of(2026,1,1,0,0).plusSeconds(random.nextInt(365*24*60*60));
        Set<Integer> used=new HashSet<>();
        List<Item> items=new ArrayList<>(Profile.ITEMS_PER_SALE);
        BigDecimal total=BigDecimal.ZERO.setScale(2);
        while (items.size()<Profile.ITEMS_PER_SALE) {
            int product=1+random.nextInt(profile.products);
            if (!used.add(product)) continue;
            int quantity=1+random.nextInt(5);
            // Desconto historico em centavos; nunca usa double para dinheiro.
            BigDecimal price=productPrice(product).subtract(BigDecimal.valueOf(random.nextInt(100),2));
            items.add(new Item(product,quantity,price));
            total=total.add(price.multiply(BigDecimal.valueOf(quantity)));
        }
        String method=List.of("PIX","CREDITO","DEBITO","DINHEIRO").get(random.nextInt(4));
        return new Sale(id,customer,employee,date,List.copyOf(items),total,method);
    }
}
