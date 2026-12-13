package vn.moc.orders.experiments;

import vn.moc.orders.MenuItem;

// A typo when overriding: "unitprice" instead of "unitPrice", with no @Override, so the compiler says nothing.
public class DrinkForgotOverride extends MenuItem {

    public DrinkForgotOverride(long id, String name, long price) {
        super(id, name, price);
    }

    // It meant to add the plastic cup fee, but this is a NEW method named "unitprice", not an override of unitPrice().
    public long unitprice() {
        return getPrice() + 3_000;
    }

    public static void main(String[] args) {
        MenuItem item = new DrinkForgotOverride(3, "Trà đào", 45_000);
        System.out.println("unitPrice() = " + item.unitPrice());
    }
}
