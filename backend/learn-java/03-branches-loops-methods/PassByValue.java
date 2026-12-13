public class PassByValue {
    static void raisePrice(long prices) {
        prices = prices + 5000;
        System.out.println("  in method: prices = " + prices);
    }

    static void raisePriceArray(long[] prices) {
        prices[0] = prices[0] + 5000;
        System.out.println("  in method: prices[0] = " + prices[0]);
    }

    public static void main(String[] args) {
        long milkCoffeePrice = 35000;
        raisePrice(milkCoffeePrice);
        System.out.println("After ordering: milkCoffeePrice = " + milkCoffeePrice);

        long[] priceList = {35000, 15000};
        raisePriceArray(priceList);
        System.out.println("After ordering: priceList[0] = " + priceList[0]);
    }
}
