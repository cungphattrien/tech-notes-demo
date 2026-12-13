package vn.moc.orders.experiments;

import vn.moc.orders.Order;
import vn.moc.orders.OrderStatus;
import vn.moc.orders.DailyOrderBook;
import vn.moc.orders.Menu;
import vn.moc.orders.Option;

// The end-of-day report of quán Mộc: revenue, statistics of paid orders, the top-spending customer.
public class TryRevenue {

    public static void main(String[] args) {
        Menu menu = Menu.ofMocShop();
        DailyOrderBook book = new DailyOrderBook();

        Order lan = new Order("Lan");                       // 2 peach teas: 90,000, done
        lan.addItem(menu.pick("tra-dao"), 2);
        Order mai = new Order("Mai");                       // 1 milk coffee: 35,000, cancelled
        mai.addItem(menu.pick("ca-phe-sua"), 1);
        Order hung = new Order("Hùng");                     // 3 iced peach teas: 144,000, 10% off, paid
        hung.addItem(menu.pick("tra-dao", Option.ICE), 3);
        Order lan2 = new Order("lan ");                     // 2 banh mi que: 30,000, paid
        lan2.addItem(menu.pick("banh-mi-que"), 2);
        Order bao = new Order("Bảo");                       // 1 bac xiu: 39,000, not paid
        bao.addItem(menu.pick("bac-xiu"), 1);
        for (Order d : new Order[] {lan, mai, hung, lan2, bao}) {
            book.receive(d);
        }
        lan.moveTo(OrderStatus.PAID);
        lan.moveTo(OrderStatus.DONE);
        mai.moveTo(OrderStatus.CANCELLED);
        hung.moveTo(OrderStatus.PAID);
        lan2.moveTo(OrderStatus.PAID);

        System.out.println("Count by status: " + book.countByStatus());
        System.out.println("Revenue: " + book.revenue());
        System.out.println("Stats of paid orders: " + book.paidOrderStats());
        System.out.println("Top-spending customer: " + book.topSpender().orElseThrow());
        System.out.println("Lan's orders: " + book.orderOf("LAN").size() + ", customers of the day: " + book.customersOfDay());
    }
}
