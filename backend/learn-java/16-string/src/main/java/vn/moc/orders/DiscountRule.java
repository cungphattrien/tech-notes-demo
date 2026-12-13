package vn.moc.orders;

// One discount rule. The contract that EVERY implementation must keep (so Order can swap one rule for another and stay correct):
//   0 <= giam(don) <= don.discountableTotal()
// that is, no negative discount, and no more than the discountable part of the order (the payable amount is never negative).
@FunctionalInterface
public interface DiscountRule {

    long discount(Order order);

    // No discount at all. Used in tests, or when the shop pauses promotions.
    DiscountRule NO_DISCOUNT = order -> 0;
}
