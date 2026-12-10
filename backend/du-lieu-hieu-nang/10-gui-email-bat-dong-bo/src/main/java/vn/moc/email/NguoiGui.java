package vn.moc.email;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Lấy việc từ hàng đợi. Ném lỗi thì Spring thử lại theo cấu hình retry; hết lần thử thì tin sang hàng đợi chết. */
@Component
class NguoiGui {

    private final GuiEmail guiEmail;

    NguoiGui(GuiEmail guiEmail) {
        this.guiEmail = guiEmail;
    }

    @RabbitListener(queues = CauHinhHangDoi.HANG_DOI)
    void nhan(String noiDung) {
        String[] p = noiDung.split(";", 2);
        guiEmail.gui(p[0], p[1]);
    }
}
