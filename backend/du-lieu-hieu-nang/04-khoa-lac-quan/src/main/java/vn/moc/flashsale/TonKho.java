package vn.moc.flashsale;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Cùng bảng ton_kho, nhưng có @Version: mỗi lần UPDATE Hibernate thêm "AND phien_ban = ?" và tăng phien_ban lên 1. */
@Entity
@Table(name = "ton_kho")
public class TonKho {
    @Id
    private String mon;
    private int soLuong;
    @Version
    private long phienBan;

    public String getMon() { return mon; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public long getPhienBan() { return phienBan; }
}
