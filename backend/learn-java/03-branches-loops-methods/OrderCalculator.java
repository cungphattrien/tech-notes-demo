public class OrderCalculator {
    // The shop rule: an order of 100,000 dong or more gets a 10% discount.
    static final long DISCOUNT_THRESHOLD = 100_000;
    static final int DISCOUNT_PERCENT = 10;

    // Add up the amount of each order line: quantity times unit price.
    static long calculateTotal(int[] quantity, long[] unitPrice) {
        long total = 0;
        for (int i = 0; i < quantity.length; i++) {
            total += quantity[i] * unitPrice[i];
        }
        return total;
    }

    // The discount amount. The fraction below 1 dong is dropped (rounded down), so the customer gets slightly less discount.
    static long calculateDiscount(long totalAmount) {
        if (totalAmount >= DISCOUNT_THRESHOLD) {
            return totalAmount * DISCOUNT_PERCENT / 100;
        }
        return 0;
    }

    // Two methods with the same name but different parameters (overload): the caller chooses the discount percent.
    static long calculateDiscount(long totalAmount, int percent) {
        if (totalAmount >= DISCOUNT_THRESHOLD) {
            return totalAmount * percent / 100;
        }
        return 0;
    }

    // How many more cheap items (priced itemPrice) does the customer still need to get the discount?
    static int missingItemCount(long totalAmount, long itemPrice) {
        int count = 0;
        while (totalAmount < DISCOUNT_THRESHOLD) {
            totalAmount += itemPrice;
            count++;
        }
        return count;
    }

    // An order that is DONE or CANCELLED does not change status any more.
    static boolean allowStatusChange(String currentStatus) {
        return switch (currentStatus) {
            case "DONE", "CANCELLED" -> false;
            case "NEW", "PAID" -> true;
            default -> throw new IllegalArgumentException("Unknown status: " + currentStatus);
        };
    }

    public static void main(String[] args) {
        String[] customer = {"Lan", "Mai", "Bảo"};
        // Each element of quantity and unitPrice is one order line; three orders use three pairs of arrays.
        int[][] orderQuantities = {{2, 1}, {3, 1}, {2, 2}};
        long[][] orderUnitPrices = {{35000, 15000}, {45000, 35000}, {35000, 15000}};

        for (int i = 0; i < customer.length; i++) {
            long total = calculateTotal(orderQuantities[i], orderUnitPrices[i]);
            long discount = calculateDiscount(total);
            System.out.println(customer[i] + ": total " + total + ", discount " + discount + ", pay " + (total - discount));
        }

        System.out.println();
        System.out.println("Boundaries of the discount rule:");
        long[] cases = {99_999, 100_000, 100_001};
        for (long total : cases) {
            System.out.println("  " + total + " -> discount " + calculateDiscount(total));
        }
        System.out.println("  15% discount on 200000 -> " + calculateDiscount(200_000, 15));

        System.out.println();
        long lanTotal = calculateTotal(orderQuantities[0], orderUnitPrices[0]);
        System.out.println("Lan currently has " + lanTotal + ", needs " + missingItemCount(lanTotal, 15_000)
                + " more banh mi que to get the discount");

        System.out.println();
        for (String tt : new String[]{"NEW", "PAID", "DONE", "CANCELLED"}) {
            System.out.println("Order is " + tt + " -> can change? " + allowStatusChange(tt));
        }
    }
}
