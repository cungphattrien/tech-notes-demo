package vn.moc.orders;

// The fixed version: add up the order total first, then apply the discount once for the whole order.
public class CorrectDiscount {

    public static void main(String[] args) {
        int[] quantity = {3, 1};
        long[] unitPrice = {45_000, 35_000};

        long total = OrderCalculator.calculateTotal(quantity, unitPrice);
        long discount = OrderCalculator.calculateDiscount(total);
        System.out.println("Total " + total + ", discount " + discount + ", to pay: " + (total - discount));
    }
}
