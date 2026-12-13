public class LoopBugs {
    public static void main(String[] args) {
        int[] quantity = {2, 1};
        long[] price = {35000, 15000};

        long total = 0;
        for (int i = 0; i <= quantity.length; i++) {
            total += quantity[i] * price[i];
        }
        System.out.println("Total: " + total);
    }
}
