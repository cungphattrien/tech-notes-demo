package vn.moc.flashsale;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Bảng ton_kho nhìn không có cột phiên bản: Hibernate không biết có xung đột. */
@Entity
@Table(name = "ton_kho")
public class TonKhoTho {
    @Id
    private String mon;
    private int soLuong;

    public String getMon() { return mon; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
}
