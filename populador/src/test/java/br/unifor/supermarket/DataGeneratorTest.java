package br.unifor.supermarket;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class DataGeneratorTest {
    @Test void sameSeedReproducesEntireSales() {
        var a=new DataGenerator(Profile.SMALL,42); var b=new DataGenerator(Profile.SMALL,42);
        for(int id=1;id<=100;id++) assertEquals(a.sale(id),b.sale(id));
    }
    @Test void differentSeedsVaryData() {
        assertNotEquals(new DataGenerator(Profile.SMALL,42).sale(1),new DataGenerator(Profile.SMALL,43).sale(1));
    }
    @Test void monetaryTotalsRelationsAndUniqueProducts() {
        for(Profile profile:Profile.values()) {
            var generator=new DataGenerator(profile,20261203);
            int anonymous=0; var methods=new HashSet<String>(); var months=new HashSet<Integer>();
            for(int id=1;id<=2000;id++) {
                var sale=generator.sale(id); var products=new HashSet<Integer>();
                assertEquals(id,sale.id()); assertTrue(sale.employee()>=1 && sale.employee()<=profile.employees);
                if(sale.customer()==null) anonymous++; else assertTrue(sale.customer()>=1 && sale.customer()<=profile.customers);
                assertEquals(10,sale.items().size()); BigDecimal sum=BigDecimal.ZERO.setScale(2);
                for(var item:sale.items()) {
                    assertTrue(products.add(item.product()));
                    assertTrue(item.product()>=1 && item.product()<=profile.products);
                    assertTrue(item.quantity()>0); assertTrue(item.price().signum()>0); assertEquals(2,item.price().scale());
                    sum=sum.add(item.price().multiply(BigDecimal.valueOf(item.quantity())));
                }
                assertEquals(sum,sale.total()); methods.add(sale.paymentMethod()); months.add(sale.date().getMonthValue());
            }
            assertTrue(anonymous>0 && anonymous<2000); assertEquals(4,methods.size()); assertEquals(12,months.size());
        }
    }
    @Test void fullProfileHasTenMillionItemsAndExpectedStock() {
        assertEquals(10_000_000L,Profile.FULL.counts().get("item_venda"));
        assertEquals(50_000L,Profile.FULL.counts().get("estoque"));
        assertEquals(10,Profile.FULL.counts().size());
    }
    @Test void pricesRemainPositiveEvenWithMaximumDiscount() {
        for(int id=1;id<=Profile.FULL.products;id++)
            assertTrue(DataGenerator.productPrice(id).subtract(new BigDecimal("0.99")).signum()>0);
    }
}
