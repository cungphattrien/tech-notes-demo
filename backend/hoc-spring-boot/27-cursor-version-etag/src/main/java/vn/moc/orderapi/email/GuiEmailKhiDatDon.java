package vn.moc.orderapi.email;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Nghe sự kiện DonDaDat và gửi email xác nhận.
// AFTER_COMMIT: chỉ chạy SAU KHI transaction đặt món commit xong. Đơn chắc chắn đã có trong database,
//   và đơn bị rollback (lỗi giữa chừng) thì không bao giờ có email.
// @Async: chạy trên luồng khác, request đặt món không phải chờ 2 giây gửi email.
@Component
public class GuiEmailKhiDatDon {

    private final EmailXacNhan email;

    public GuiEmailKhiDatDon(EmailXacNhan email) {
        this.email = email;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void khiDatDon(DonDaDat suKien) {
        email.guiXacNhan(suKien.orderId());
    }
}
