package com.moc.orderapi;

/** The rule of the Moc shop: an order of 100,000 dong or more gets 10% off. Money is in dong, whole numbers. */
final class TotalCalculator {

    static final long DISCOUNT_THRESHOLD = 100_000;

    private TotalCalculator() {}

    static long calculate(long subtotal) {
        return subtotal >= DISCOUNT_THRESHOLD ? subtotal - subtotal / 10 : subtotal;
    }
}
