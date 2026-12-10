package vn.moc.orderapi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TinhTienTest {

    @Test
    void donDuoiNguongKhongGiam() {
        assertEquals(99_999, TinhTien.tinh(99_999));
    }

    @Test
    void donDungNguongDuocGiam10Phan100() {
        assertEquals(90_000, TinhTien.tinh(100_000));
    }

    @Test
    void donLonDuocGiam10Phan100() {
        assertEquals(225_000, TinhTien.tinh(250_000));
    }
}
