package vn.moc.orderapi;

import java.util.List;

// Một trang đơn theo con trỏ. tiepTheo là con trỏ để xin trang sau; null nghĩa là đã hết đơn.
public record TrangDon(List<DonTomTat> noiDung, String tiepTheo) {
}
