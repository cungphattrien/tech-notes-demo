package vn.moc.donhang;

import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;

// Giờ vàng: trong khung giờ [tu, den) THEO GIỜ CỦA QUÁN, mọi đơn được giảm phần trăm.
// Giờ hiện tại lấy từ Clock được truyền vào (không gọi thẳng LocalTime.now()), để test đặt được giờ tùy ý.
public class GiamGioVang implements QuyTacGiamGia {

    // Múi giờ của quán Mộc. "14 giờ" của giờ vàng là 14 giờ ở Việt Nam, dù máy chủ đặt ở đâu.
    public static final ZoneId GIO_QUAN = ZoneId.of("Asia/Ho_Chi_Minh");

    private final LocalTime tu;
    private final LocalTime den;
    private final int phanTram;
    private final Clock dongHo;
    private final ZoneId vungGio;

    public GiamGioVang(LocalTime tu, LocalTime den, int phanTram, Clock dongHo, ZoneId vungGio) {
        this.tu = tu;
        this.den = den;
        this.phanTram = phanTram;
        this.dongHo = dongHo;
        this.vungGio = vungGio;
    }

    // Constructor cũ: lấy múi giờ của chính đồng hồ. Đúng khi đồng hồ là giờ Việt Nam,
    // SAI khi máy chủ chạy giờ UTC (bài java.time). Giữ lại để code cũ còn biên dịch được.
    public GiamGioVang(LocalTime tu, LocalTime den, int phanTram, Clock dongHo) {
        this(tu, den, phanTram, dongHo, dongHo.getZone());
    }

    @Override
    public long giam(Order don) {
        LocalTime bayGio = LocalTime.ofInstant(dongHo.instant(), vungGio);
        if (!bayGio.isBefore(tu) && bayGio.isBefore(den)) {
            return don.tongDuocGiamGia() * phanTram / 100;
        }
        return 0;
    }
}
