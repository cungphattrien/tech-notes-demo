package vn.moc.orderapi.delivery;

// The shipment that the delivery service returns: the shipment code and the shipping fee (dong).
public record Shipment(String shipmentCode, long shippingFee) {
}
