package vn.moc.orders.experiments;

import vn.moc.orders.MenuItem;
import vn.moc.orders.Menu;
import vn.moc.orders.Option;

// Ordering through the Factory: the caller only says the code and gets the right kind of item at the right price.
public class TryMenu {

    public static void main(String[] args) {
        Menu menu = Menu.ofMocShop();

        MenuItem peachTea = menu.pick("tra-dao", Option.ICE, Option.TAPIOCA);
        MenuItem pastry = menu.pick("banh-mi-que");
        System.out.println(peachTea.getClass().getSimpleName() + ": " + peachTea.description() + " = " + peachTea.unitPrice());
        System.out.println(pastry.getClass().getSimpleName() + ": " + pastry.description() + " = " + pastry.unitPrice());

        try {
            menu.pick("tra-sua");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
        try {
            menu.pick("banh-mi-que", Option.ICE);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
