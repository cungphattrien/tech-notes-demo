package vn.moc.orderapi;

/** Quy tắc của quán Mộc: đơn từ 100.000 đồng trở lên được giảm 10%. Tiền tính bằng đồng, số nguyên. */
final class TinhTien {

    static final long NGUONG_GIAM_GIA = 100_000;

    private TinhTien() {}

    static long tinh(long tongTam) {
        return tongTam >= NGUONG_GIAM_GIA ? tongTam - tongTam / 10 : tongTam;
    }
}
