package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.text.Normalizer;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class NameNormalizerTest {

    static final String HUNG_NFD = Normalizer.normalize("Hùng", Normalizer.Form.NFD);

    @Test
    void nameTrimsEdgesAndCollapsesInnerSpaces() {
        assertEquals("Nguyễn Văn Lan", NameNormalizer.name("  Nguyễn   Văn  Lan "));
    }

    @Test
    void nameIsNormalizedToComposedForm() {
        assertEquals(5, HUNG_NFD.length());
        assertEquals("Hùng", NameNormalizer.name(HUNG_NFD));
        assertEquals(4, NameNormalizer.name(HUNG_NFD).length());
    }

    @Test
    void compareKeyIgnoresCase() {
        assertEquals(NameNormalizer.compareKey("Lan"), NameNormalizer.compareKey(" LAN "));
        assertEquals("đức", NameNormalizer.compareKey("ĐỨC"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0901234567", "090 123 4567", "090.123.4567", "090-123-4567", "+84 90 123 4567", "84901234567"})
    void phoneInManyFormatsGivesOneResult(String typing) {
        assertEquals("0901234567", NameNormalizer.phone(typing));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12 Lý Thường Kiệt", "090123456", "09012345678", "1901234567"})
    void invalidPhoneIsStillRejected(String book) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> NameNormalizer.phone(book));
        assertEquals("Invalid phone number: " + book, error.getMessage());
    }

    @Test
    void regularIsRecognisedHoweverTyped() {
        RegularCustomerDiscount regulars = new RegularCustomerDiscount(Set.of("Lan", "Hùng"), 5);
        for (String name : new String[] {"Lan", "lan", "Lan ", "  LAN", HUNG_NFD}) {
            Order order = new Order(name, regulars);
            order.addItem(Menu.ofMocShop().pick("tra-dao"), 2);   // 90.000
            assertEquals(4_500, order.discount(), "customer: [" + name + "]");
        }
    }

    @Test
    void orderStoresNormalizedName() {
        assertEquals("Lan", new Order("  Lan  ").getCustomerName());
        assertEquals("0901234567",
                Order.forCustomer("Hùng").deliveryAddress(" 12  Lý Thường Kiệt ").phone("090 123 4567").build().getPhone());
    }
}
