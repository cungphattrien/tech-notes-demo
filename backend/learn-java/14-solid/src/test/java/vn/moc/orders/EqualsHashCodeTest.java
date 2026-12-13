package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EqualsHashCodeTest {

    MenuItem icedPeachTeaWithTapioca() {
        return new Drink(3, "Trà đào", 45_000, Option.ICE, Option.TAPIOCA);
    }

    @Test
    void twoIdenticalItemsAreEqualWithSameHashCode() {
        MenuItem a = icedPeachTeaWithTapioca();
        MenuItem b = icedPeachTeaWithTapioca();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void optionOrderDoesNotMatter() {
        MenuItem a = new Drink(3, "Trà đào", 45_000, Option.ICE, Option.TAPIOCA);
        MenuItem b = new Drink(3, "Trà đào", 45_000, Option.TAPIOCA, Option.ICE);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentOptionsMeanDifferentItem() {
        assertNotEquals(icedPeachTeaWithTapioca(), new Drink(3, "Trà đào", 45_000, Option.ICE));
    }

    @Test
    void differentKindsAreNotEqualBothWays() {
        MenuItem pastry = new Pastry(4, "Bánh mì que", 15_000);
        MenuItem drink = new Drink(4, "Bánh mì que", 15_000);

        assertFalse(pastry.equals(drink));
        assertFalse(drink.equals(pastry));
    }

    @Test
    void comparingWithNullAndOtherTypeIsFalseNotThrow() {
        MenuItem item = icedPeachTeaWithTapioca();

        assertFalse(item.equals(null));
        assertFalse(item.equals("Trà đào"));
    }

    @Test
    void hashMapCountsCupsPerItemCorrectly() {
        Map<MenuItem, Integer> cups = new HashMap<>();
        for (MenuItem item : List.of(icedPeachTeaWithTapioca(), new Drink(1, "Cà phê sữa", 35_000), icedPeachTeaWithTapioca())) {
            cups.merge(item, 1, Integer::sum);
        }

        assertEquals(2, cups.size());
        assertEquals(2, cups.get(icedPeachTeaWithTapioca()));
    }

    @Test
    void hashSetFindsFreshlyCreatedItem() {
        Set<MenuItem> favourite = new HashSet<>(Set.of(new Drink(1, "Cà phê sữa", 35_000)));

        assertTrue(favourite.contains(new Drink(1, "Cà phê sữa", 35_000)));
    }

    @Test
    void voucherIsARecordWithEqualsAndToString() {
        assertEquals(new Voucher(100_000), new Voucher(100_000));
        assertEquals("Voucher[faceValue=100000]", new Voucher(100_000).toString());
    }

    @Test
    void drinkToStringIsReadable() {
        assertEquals("Drink[id=1, name=Cà phê sữa, price=35000, options=[Option[name=nóng, surcharge=0]]]",
                new Drink(1, "Cà phê sữa", 35_000, Option.HOT).toString());
    }
}
