package vn.moc.donhang;

// Một món đọc lại từ file: chỉ còn mã, mô tả, đơn giá và cờ giảm giá đã lưu lúc đặt.
// Record cài được interface: các accessor ma(), moTa(), donGia(), duocGiamGia() trùng đúng tên method của CoTheBan.
// Đơn đọc lại giữ GIÁ LÚC ĐẶT, không hỏi lại thực đơn (thực đơn có thể đã đổi giá từ hôm đó).
public record MonDaLuu(String ma, String moTa, long donGia, boolean duocGiamGia) implements CoTheBan {
}
