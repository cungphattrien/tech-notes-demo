package vn.moc.orderapi.giaohang;

// Chuyến giao hàng mà dịch vụ giao hàng trả về: mã chuyến và phí ship (đồng).
public record ChuyenGiao(String maChuyen, long phiShip) {
}
