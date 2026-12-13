package vn.moc.orders;

// The version with a logic bug: the discount is applied PER LINE instead of on the order total.
public class BuggyDiscount {

    static long calculatePayable(int[] quantity, long[] unitPrice) {
        long payable = 0;
        for (int i = 0; i < quantity.length; i++) {
            long lineTotal = quantity[i] * unitPrice[i];
            if (lineTotal >= 100_000) {
                lineTotal = lineTotal - lineTotal * 10 / 100;
            }
            payable += lineTotal;
        }
        return payable;
    }

    public static void main(String[] args) {
        // Mai's order: 3 peach teas (45000) + 1 milk coffee (35000). Total 170000, so the discount should be 17000.
        int[] quantity = {3, 1};
        long[] unitPrice = {45_000, 35_000};
        System.out.println("To pay: " + calculatePayable(quantity, unitPrice));
    }
}
