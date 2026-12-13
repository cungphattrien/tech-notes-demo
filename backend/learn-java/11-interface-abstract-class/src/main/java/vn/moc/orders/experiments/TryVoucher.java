package vn.moc.orders.experiments;

import vn.moc.orders.Drink;
import vn.moc.orders.Order;
import vn.moc.orders.Voucher;

// The same order: one 100,000 voucher and one 35,000 milk coffee. Compare the two ways to implement the voucher.
public class TryVoucher {

    public static void main(String[] args) {
        Drink milkCoffee = new Drink(1, "Cà phê sữa", 35_000, false);

        Order inherited = new Order("Hùng");
        inherited.addItem(new InheritedVoucher(100_000), 1);
        inherited.addItem(milkCoffee, 1);
        System.out.println("Voucher extends MenuItem   : code " + inherited.getLines().get(0).getCode()
                + ", total " + inherited.totalAmount() + ", discount " + inherited.discount());

        Order viaInterface = new Order("Hùng");
        viaInterface.addItem(new Voucher(100_000), 1);
        viaInterface.addItem(milkCoffee, 1);
        System.out.println("Voucher implements Sellable: code " + viaInterface.getLines().get(0).getCode()
                + ", total " + viaInterface.totalAmount() + ", discount " + viaInterface.discount());
    }
}
