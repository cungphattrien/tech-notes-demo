package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import vn.moc.orderapi.dto.OrderResponse;

// Auditing: ai tạo, ai sửa đơn lần cuối. Không dùng @Transactional: mỗi lời gọi service commit thật,
// để INSERT và UPDATE chạy thật và auditing được gọi như khi chạy ứng dụng.
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class AuditingTest {

    @Autowired
    OrderService service;

    @Autowired
    OrderRepository orders;

    // Đơn tạo trong test này (đã commit): xóa sau mỗi test để các test khác vẫn thấy đúng dữ liệu mẫu.
    final List<Long> donDaTao = new ArrayList<>();

    OrderResponse datMon(String khach) {
        OrderResponse moi = service.datMon(khach, List.of(new OrderService.DongDat(1, 1)));
        donDaTao.add(moi.id());
        return moi;
    }

    // Đổi người đang đăng nhập giữa chừng (@WithMockUser chỉ cho một người cho cả test).
    static void dangNhap(String ten) {
        SecurityContextHolder.setContext(new SecurityContextImpl(
                new UsernamePasswordAuthenticationToken(ten, null, List.of())));
    }

    @AfterEach
    void donDep() {
        SecurityContextHolder.clearContext();
        orders.deleteAllById(donDaTao);
    }

    @Test
    void taoDonGhiNguoiTaoVaThoiGian() {
        dangNhap("thu-ngan");

        OrderResponse moi = datMon("Minh");

        assertThat(moi.createdBy()).isEqualTo("thu-ngan");
        assertThat(moi.createdAt()).isNotNull();
        assertThat(moi.updatedBy()).isEqualTo("thu-ngan");
    }

    @Test
    void doiSoLuongCuaNguoiKhacGhiNguoiSuaCuoi() {
        dangNhap("thu-ngan");
        OrderResponse moi = datMon("Minh");

        dangNhap("quan-ly");
        OrderResponse traVe = service.doiSoLuong(moi.id(), moi.lines().get(0).id(), 3);
        OrderResponse docLai = service.xemDon(moi.id());

        // Response của chính lần sửa cũng phải đúng (thiếu flush trước khi dựng DTO, nó vẫn ghi thu-ngan).
        assertThat(traVe.updatedBy()).isEqualTo("quan-ly");

        // Thiếu daDoi() trong Order, chỉ bảng order_lines đổi: updatedBy vẫn là thu-ngan.
        assertThat(docLai.updatedBy()).isEqualTo("quan-ly");
        assertThat(docLai.updatedAt()).isAfter(moi.updatedAt());
        assertThat(docLai.createdBy()).isEqualTo("thu-ngan");   // người tạo không đổi
        // database lưu tới micro giây, Java tạo tới nano giây: so gần đúng trong 1 mili giây
        assertThat(docLai.createdAt()).isCloseTo(moi.createdAt(), within(1, ChronoUnit.MILLIS));
    }

    @Test
    void khongDangNhapThiKhongGhiTen() {
        OrderResponse moi = datMon("Minh");

        assertThat(moi.createdBy()).isNull();
        assertThat(moi.createdAt()).isNotNull();
    }
}
