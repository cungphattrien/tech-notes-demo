package vn.moc.donhang;

// Một dòng của bảng món bán chạy. Record: Java tự sinh constructor, hai method đọc ten() và soLuong(),
// equals, hashCode và toString từ đúng hai thành phần này. Mọi trường đều final, không có setter.
public record MonBanChay(String ten, int soLuong) {

    // Compact constructor: chỉ viết phần kiểm tra, Java tự gán các trường sau đó.
    public MonBanChay {
        if (ten == null || ten.isBlank()) {
            throw new IllegalArgumentException("Tên món không được trống");
        }
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0: " + soLuong);
        }
    }
}
