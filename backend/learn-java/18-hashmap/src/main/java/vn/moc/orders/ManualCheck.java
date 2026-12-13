package vn.moc.orders;

// "By hand" checking: call the method yourself, compare the result yourself, print it yourself. See the post for why this is not enough.
public class ManualCheck {

    public static void main(String[] args) {
        check("order of exactly 100,000", OrderCalculator.calculateDiscount(100_000), 10_000);
        check("order 99,999", OrderCalculator.calculateDiscount(99_999), 0);
        check("Mai's order 170,000", OrderCalculator.calculateDiscount(170_000), 17_000);
    }

    static void check(String name, long actual, long expected) {
        if (actual == expected) {
            System.out.println("RIGHT " + name);
        } else {
            System.out.println("WRONG " + name + ": expected " + expected + " but got " + actual);
        }
    }
}
