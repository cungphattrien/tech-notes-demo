package vn.moc.donhang.thunghiem;

import java.util.Objects;

// MonBanChay viết bằng class thường, để so với record MonBanChay (một dòng khai báo cộng phần kiểm tra).
// Muốn đủ như record phải tự viết: trường final, constructor, getter, equals, hashCode, toString.
public final class MonBanChayKieuClass {

    private final String ten;
    private final int soLuong;

    public MonBanChayKieuClass(String ten, int soLuong) {
        if (ten == null || ten.isBlank()) {
            throw new IllegalArgumentException("Tên món không được trống");
        }
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0: " + soLuong);
        }
        this.ten = ten;
        this.soLuong = soLuong;
    }

    public String ten() {
        return ten;
    }

    public int soLuong() {
        return soLuong;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MonBanChayKieuClass khac)) {
            return false;
        }
        return soLuong == khac.soLuong && ten.equals(khac.ten);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ten, soLuong);
    }

    @Override
    public String toString() {
        return "MonBanChayKieuClass[ten=" + ten + ", soLuong=" + soLuong + "]";
    }
}
