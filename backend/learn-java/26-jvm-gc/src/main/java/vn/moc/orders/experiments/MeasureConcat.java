package vn.moc.orders.experiments;

// Join N lines of an end-of-day report: with += on String, and with StringBuilder.
// Every += creates a NEW String and copies all the old content, so the total work grows with N squared.
public class MeasureConcat {

    static String plusTable(int n) {
        String s = "";
        for (int i = 0; i < n; i++) {
            s += "Order " + i + ": 2 x Trà đào\n";
        }
        return s;
    }

    static String builderTable(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append("Order ").append(i).append(": 2 x Trà đào\n");
        }
        return sb.toString();
    }

    static long measureMs(Runnable tasks) {
        long start = System.nanoTime();
        tasks.run();
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) {
        plusTable(2_000);       // run once so the JIT compiles before measuring
        builderTable(2_000);
        for (int n : new int[] {10_000, 20_000, 40_000}) {
            long plusTime = measureMs(() -> plusTable(n));
            long builder = measureMs(() -> builderTable(n));
            System.out.printf("N = %,d lines: += took %,d ms, StringBuilder took %,d ms, same result: %b%n",
                    n, plusTime, builder, plusTable(n).equals(builderTable(n)));
        }
    }
}
