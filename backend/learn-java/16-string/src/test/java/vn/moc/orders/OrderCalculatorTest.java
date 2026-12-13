package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderCalculatorTest {

    @Test
    void totalIsSumOfAllLines() {
        // Mai's order: 3 peach teas at 45,000 and 1 milk coffee at 35,000
        int[] quantity = {3, 1};
        long[] unitPrice = {45_000, 35_000};

        long total = OrderCalculator.calculateTotal(quantity, unitPrice);

        assertEquals(170_000, total);
    }

    @Test
    void orderAtThresholdGetsDiscount() {
        assertEquals(10_000, OrderCalculator.calculateDiscount(100_000));
    }

    @Test
    void orderBelowThresholdGetsNoDiscount() {
        assertEquals(0, OrderCalculator.calculateDiscount(99_999));
    }

    @ParameterizedTest(name = "total {0} dong gives discount {1}")
    @CsvSource({
            "0,       0",
            "99999,   0",
            "100000,  10000",
            "170000,  17000",
            "100005,  10000"
    })
    @DisplayName("Threshold discount of 100,000 dong")
    void thresholdDiscount(long total, long expectedDiscount) {
        assertEquals(expectedDiscount, OrderCalculator.calculateDiscount(total));
    }

    @Test
    void arraysOfDifferentLengthThrow() {
        int[] quantity = {3, 1};
        long[] unitPrice = {45_000};

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> OrderCalculator.calculateTotal(quantity, unitPrice));

        assertEquals("There are 2 quantities but 1 unit prices", error.getMessage());
    }

    @Test
    void negativeTotalThrows() {
        assertThrows(IllegalArgumentException.class, () -> OrderCalculator.calculateDiscount(-5_000));
    }

    @Test
    void buy6CupsGet2Free() {
        assertEquals(2, OrderCalculator.freeCups(6));
    }
}
