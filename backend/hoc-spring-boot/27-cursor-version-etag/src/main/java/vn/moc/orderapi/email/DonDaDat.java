package vn.moc.orderapi.email;

// Sự kiện: một đơn vừa được đặt. OrderService phát nó ra; ai quan tâm (gửi email...) tự lắng nghe.
public record DonDaDat(long orderId) {
}
