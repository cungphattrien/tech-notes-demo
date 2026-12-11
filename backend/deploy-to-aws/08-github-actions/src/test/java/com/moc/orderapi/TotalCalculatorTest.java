package com.moc.orderapi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TotalCalculatorTest {

    @Test
    void orderBelowThresholdGetsNoDiscount() {
        assertEquals(99_999, TotalCalculator.calculate(99_999));
    }

    @Test
    void orderExactlyAtThresholdGetsTenPercentOff() {
        assertEquals(90_000, TotalCalculator.calculate(100_000));
    }

    @Test
    void largeOrderGetsTenPercentOff() {
        assertEquals(225_000, TotalCalculator.calculate(250_000));
    }
}
