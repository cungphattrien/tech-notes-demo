package vn.moc.orders.experiments;

import vn.moc.orders.Order;

// The same mix-up of order: with a many-parameter constructor and with the Builder.
public class TryWrongParams {

    public static void main(String[] args) {
        // The author mixed up the order: phone first, address second.
        DeliveryOrderManyParams order = new DeliveryOrderManyParams("Hùng", "0901234567", "12 Lý Thường Kiệt, Quận 10", "Less ice");
        System.out.println(order.deliverySlip());

        System.out.println("---- The same mistake with the Builder ----");
        Order.forCustomer("Hùng")
                .deliveryAddress("0901234567")
                .phone("12 Lý Thường Kiệt, Quận 10")
                .build();
    }
}
