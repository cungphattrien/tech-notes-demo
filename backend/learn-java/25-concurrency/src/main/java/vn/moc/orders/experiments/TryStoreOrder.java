package vn.moc.orders.experiments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import vn.moc.orders.OrderStore;
import vn.moc.orders.Order;
import vn.moc.orders.OrderStatus;
import vn.moc.orders.Menu;
import vn.moc.orders.Option;

// Save three orders to JSON, print the file, read it back and compare the amounts.
public class TryStoreOrder {

    public static void main(String[] args) throws IOException {
        Menu menu = Menu.ofMocShop();

        Order lan = new Order("Lan");
        lan.addItem(menu.pick("tra-dao", Option.ICE), 2);
        lan.addItem(menu.pick("banh-mi-que"), 1);
        lan.moveTo(OrderStatus.PAID);

        Order hung = Order.forCustomer("Hùng")
                .deliveryAddress("12 Lý Thường Kiệt, Quận 10")
                .phone("090 123 4567")
                .note("Ít đá; gọi trước khi tới")      // has a ; that the home-made format of the previous post cannot hold
                .build();
        hung.addItem(menu.pick("ca-phe-sua"), 1);

        Order mai = new Order("Mai");
        mai.addItem(menu.pick("bac-xiu"), 1);
        mai.moveTo(OrderStatus.CANCELLED);

        Path file = Path.of("data", "order-book", "2026-12-12.json");
        OrderStore save = new OrderStore();
        save.write(List.of(lan, hung, mai), file);
        System.out.println(Files.readString(file));

        List<Order> readBack = save.doc(file);
        for (Order d : readBack) {
            System.out.printf("%-5s %-10s %,7d dong  delivery: %s%n", d.getCustomerName(), d.getStatus(), d.payable(),
                    d.isDelivery() ? d.getDeliveryAddress() + " (" + d.getNote() + ")" : "none");
        }
    }
}
