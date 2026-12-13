package vn.moc.orders.experiments;

// The first approach when the shop starts delivering: add parameters to the constructor.
// Three String parameters side by side: passing them in the wrong order still compiles.
public class DeliveryOrderManyParams {
    final String customer;
    final String deliveryAddress;
    final String phone;
    final String note;

    public DeliveryOrderManyParams(String customer, String deliveryAddress, String phone, String note) {
        this.customer = customer;
        this.deliveryAddress = deliveryAddress;
        this.phone = phone;
        this.note = note;
    }

    public String deliverySlip() {
        return "Customer: " + customer + "\nDeliver to: " + deliveryAddress + "\nPhone: " + phone + "\nNote: " + note;
    }
}
