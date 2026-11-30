package vn.moc.donhang;

// Một dòng món trong file JSON. Chỉ là dữ liệu để lưu, tách khỏi OrderLine (class của nghiệp vụ).
public record DongJson(String ma, String ten, int soLuong, long donGia, boolean duocGiamGia) {
}
