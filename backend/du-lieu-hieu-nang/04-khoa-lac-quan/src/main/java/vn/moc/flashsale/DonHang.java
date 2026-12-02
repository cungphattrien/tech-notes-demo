package vn.moc.flashsale;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "don_hang")
public class DonHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String khach;
    private String mon;
    private int soLuong;

    protected DonHang() {}

    public DonHang(String khach, String mon, int soLuong) {
        this.khach = khach;
        this.mon = mon;
        this.soLuong = soLuong;
    }
}
