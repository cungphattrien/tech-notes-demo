public class DataTypeErrors {
    public static void main(String[] args) {
        // 1. int overflow: adding two valid numbers gives a negative number
        int monthRevenue = 2_000_000_000;
        int addedRevenue = 500_000_000;
        int total = monthRevenue + addedRevenue;
        System.out.println("1. int: " + monthRevenue + " + " + addedRevenue + " = " + total);

        long totalLong = (long) monthRevenue + addedRevenue;
        System.out.println("   long: " + totalLong);

        try {
            Math.addExact(monthRevenue, addedRevenue);
        } catch (ArithmeticException e) {
            System.out.println("   Math.addExact reports an error: " + e);
        }

        // 2. double and money: the error is small but real
        System.out.println("2. 0.1 + 0.2 = " + (0.1 + 0.2));
        System.out.println("   0.1 + 0.2 == 0.3 ? " + (0.1 + 0.2 == 0.3));

        // 15% surcharge on a 3000 dong item: it should be 3450
        double surchargeDouble = 3000 * 1.15;
        System.out.println("   3000 * 1.15 = " + surchargeDouble + "  -> (long) = " + (long) surchargeDouble);
        long surchargeInt = 3000 * 115 / 100;
        System.out.println("   3000 * 115 / 100 (integers only) = " + surchargeInt);

        // 3. dividing two integers drops the fraction
        long orderTotal = 99999;
        System.out.println("3. 99999 / 10 = " + (orderTotal / 10) + "   (not 9999.9)");
        System.out.println("   99999 / 10.0 = " + (orderTotal / 10.0));

        // 4. casting a floating-point number to an integer drops the fraction, it does not round
        double number = 3.99;
        System.out.println("4. (int) 3.99 = " + (int) number + "   Math.round(3.99) = " + Math.round(number));
    }
}
