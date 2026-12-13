public class ManualOrderCalc {
    public static void main(String[] args) {
        // Lan's order: 2 milk coffees (35000) + 1 banh mi que (15000)
        long total1 = 2 * 35000 + 1 * 15000;
        long discount1 = 0;
        if (total1 > 100000) {
            discount1 = total1 / 10;
        }
        System.out.println("Lan : total " + total1 + ", discount " + discount1 + ", pay " + (total1 - discount1));

        // Mai's order: 3 peach teas (45000) + 1 milk coffee (35000)
        long total2 = 3 * 45000 + 1 * 35000;
        long discount2 = 0;
        if (total2 > 100000) {
            discount2 = total2 / 10;
        }
        System.out.println("Mai : total " + total2 + ", discount " + discount2 + ", pay " + (total2 - discount2));

        // Bao's order: 2 milk coffees (35000) + 2 banh mi que (15000)
        long total3 = 2 * 35000 + 2 * 15000;
        long discount3 = 0;
        if (total3 > 100000) {
            discount3 = total3 / 10;
        }
        System.out.println("Bao : total " + total3 + ", discount " + discount3 + ", pay " + (total3 - discount3));
    }
}
