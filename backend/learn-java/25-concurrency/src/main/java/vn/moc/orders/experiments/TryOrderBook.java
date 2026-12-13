package vn.moc.orders.experiments;

import vn.moc.orders.Order;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;
import vn.moc.orders.Option;

// A morning at quán Mộc through DailyOrderBook: receive orders, cancel, prepare, look up and run statistics.
public class TryOrderBook {

    public static void main(String[] args) {
        Menu menu = Menu.ofMocShop();
        DailyOrderBook book = new DailyOrderBook();

        Order lan = new Order("Lan");
        lan.addItem(menu.pick("tra-dao", Option.ICE), 2);
        Order mai = new Order("Mai");
        mai.addItem(menu.pick("ca-phe-sua"), 1);
        Order hung = new Order("Hùng");
        hung.addItem(menu.pick("tra-dao", Option.ICE), 1);
        hung.addItem(menu.pick("banh-mi-que"), 2);
        Order bao = new Order("Bảo");                       // open an order and order nothing
        Order lanOrder2 = new Order("lan ");
        lanOrder2.addItem(menu.pick("ca-phe-sua"), 3);

        for (Order order : new Order[] {lan, mai, hung, bao, lanOrder2}) {
            System.out.println("Received order code " + book.receive(order) + " of " + order.getCustomerName());
        }

        book.cancel(2);
        System.out.println("Cancel code 2. Find code 3: " + book.find(3).map(Order::getCustomerName).orElse("?") + ", find code 2: " + book.find(2));
        System.out.println("Prepare next: code " + book.nextToPrepare().orElseThrow() + ", then code " + book.nextToPrepare().orElseThrow() + "; still waiting " + book.ordersWaitingForPrep());
        System.out.println("Lan's orders: " + book.orderOf("LAN").size());
        System.out.println("Customers of the day: " + book.customersOfDay());
        System.out.println("Remove empty orders: " + book.removeEmptyOrders() + ", remaining " + book.orderCount() + " orders, waiting for preparation " + book.ordersWaitingForPrep());
        System.out.println("Quantity per item: " + book.quantityByItem());
        System.out.println("Best seller: " + book.bestSeller(2));
    }
}
