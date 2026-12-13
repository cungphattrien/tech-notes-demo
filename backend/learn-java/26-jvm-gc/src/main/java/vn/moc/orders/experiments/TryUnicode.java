package vn.moc.orders.experiments;

import java.text.Normalizer;
import java.util.Set;
import vn.moc.orders.RegularCustomerDiscount;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// The same word "Hùng" in two Unicode encodings:
// NFC (precomposed): "ù" is ONE character. NFD (decomposed): "u" + grave accent is TWO characters.
// A keyboard on Windows usually types NFC; data copied from macOS or some apps may be NFD.
public class TryUnicode {

    public static void main(String[] args) {
        String nfc = "Hùng";
        String nfd = Normalizer.normalize(nfc, Normalizer.Form.NFD);   // simulate a name typed on another machine

        System.out.println("Prints: " + nfc + " / " + nfd);
        System.out.println("length: " + nfc.length() + " / " + nfd.length());
        System.out.println("equals: " + nfc.equals(nfd));
        System.out.println("Second character: " + unicodeCode(nfc.charAt(1)) + " / " + unicodeCode(nfd.charAt(1)) + " " + unicodeCode(nfd.charAt(2)));

        RegularCustomerDiscount regulars = new RegularCustomerDiscount(Set.of("Hùng"), 5);
        for (String name : new String[] {nfc, nfd}) {
            Order order = new Order(name, regulars);
            order.addItem(Menu.ofMocShop().pick("tra-dao"), 2);
            System.out.println("Regular customer discount for " + name + " (" + name.length() + " characters): " + order.discount());
        }
    }

    static String unicodeCode(char c) {
        return String.format("U+%04X", (int) c);
    }
}
