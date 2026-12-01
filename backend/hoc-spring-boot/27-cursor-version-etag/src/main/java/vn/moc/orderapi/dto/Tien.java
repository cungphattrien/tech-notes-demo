package vn.moc.orderapi.dto;

// Số tiền kèm đơn vị: dùng ở phiên bản 2.0 của API, thay cho số nguyên trần của phiên bản 1.0.
public record Tien(long soTien, String donVi) {
}
