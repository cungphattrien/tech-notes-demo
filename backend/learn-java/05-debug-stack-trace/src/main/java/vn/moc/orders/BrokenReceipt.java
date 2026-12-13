package vn.moc.orders;

// The program will crash: the order has an item code that is not in the menu.
public class BrokenReceipt {

    static final String[] ITEM_NAME = {"Cà phê sữa", "Bạc xỉu", null, "Bánh mì que"}; // index 2 has no name yet

    static String formatLine(int itemCode, int quantity) {
        String name = ITEM_NAME[itemCode];
        return quantity + " x " + name + " (" + name.length() + " characters)";
    }

    static void printReceipt(int orderCode, int[] itemCodes, int[] quantities) {
        try {
            for (int i = 0; i < itemCodes.length; i++) {
                System.out.println(formatLine(itemCodes[i], quantities[i]));
            }
        } catch (NullPointerException e) {
            throw new IllegalStateException("Cannot print the receipt of order " + orderCode, e);
        }
    }

    public static void main(String[] args) {
        printReceipt(7, new int[]{0, 2}, new int[]{2, 1});
    }
}
