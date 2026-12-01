package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import vn.moc.orderapi.email.DonDaDat;
import org.springframework.test.util.ReflectionTestUtils;
import vn.moc.orderapi.dto.DtoMapperImpl;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.loi.KhongTheHuyException;
import vn.moc.orderapi.loi.MonKhongTonTaiException;

// Unit test: chỉ OrderService là thật. Repository, nhật ký, cổng thanh toán là mock (đồ giả do Mockito tạo):
// không Spring, không database, không Docker. Mỗi test kiểm một quyết định của service.
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderRepository orders;

    @Mock
    MenuRepository menu;

    @Mock
    NhatKyService nhatKy;

    @Mock
    CongThanhToan thanhToan;

    @Mock
    ApplicationEventPublisher suKien;

    OrderService service;

    @BeforeEach
    void taoService() {
        // DtoMapperImpl là class thường do MapStruct sinh: dùng bản thật, không cần giả.
        service = new OrderService(orders, menu, new DtoMapperImpl(), nhatKy, thanhToan, suKien);
    }

    // Một đơn có id và trạng thái tùy ý. Order không có setter cho hai trường này (chỉ Hibernate và các
    // method nghiệp vụ được đổi), nên test đặt thẳng vào trường bằng ReflectionTestUtils.
    Order don(long id, OrderStatus trangThai) {
        Order don = new Order("Lan");
        don.themMon(new MenuItem("Trà đào", 45_000, null), 2);    // 90.000
        ReflectionTestUtils.setField(don, "id", id);
        ReflectionTestUtils.setField(don, "status", trangThai);
        return don;
    }

    @Test
    void huyDonMoiKhongGoiCongThanhToan() throws Exception {
        when(orders.timDayDu(7L)).thenReturn(Optional.of(don(7, OrderStatus.NEW)));

        OrderResponse kq = service.huyDon(7L, "Khách đổi ý");

        assertThat(kq.status()).isEqualTo(OrderStatus.CANCELLED);
        verify(nhatKy).ghi(7L, "HUY", "Khách đổi ý");
        verify(thanhToan, never()).hoanTien(anyLong(), anyLong());
    }

    @Test
    void huyDonDaTraThiHoanDungSoTien() throws Exception {
        when(orders.timDayDu(7L)).thenReturn(Optional.of(don(7, OrderStatus.PAID)));

        service.huyDon(7L, "Hết món");

        verify(thanhToan).hoanTien(7L, 90_000);
        verify(nhatKy).ghi(7L, "HOAN_TIEN", "90000 đồng");
    }

    @Test
    void congLoiThiGhiNhatKyDocLapRoiNemTiep() throws Exception {
        when(orders.timDayDu(7L)).thenReturn(Optional.of(don(7, OrderStatus.PAID)));
        doThrow(new ThanhToanException("Cổng không phản hồi")).when(thanhToan).hoanTien(7L, 90_000);

        assertThatThrownBy(() -> service.huyDon(7L, "Hết món"))
                .isInstanceOf(ThanhToanException.class);

        verify(nhatKy).ghiDocLap(7L, "HOAN_TIEN_LOI", "Cổng không phản hồi");
        verify(nhatKy, never()).ghi(eq(7L), eq("HOAN_TIEN"), any());
    }

    @Test
    void donDaXongKhongHuyDuoc() {
        when(orders.timDayDu(7L)).thenReturn(Optional.of(don(7, OrderStatus.DONE)));

        assertThatThrownBy(() -> service.huyDon(7L, "Muộn quá"))
                .isInstanceOf(KhongTheHuyException.class);
    }

    @Test
    void datMonLayGiaHienTaiCuaMon() {
        MenuItem traDao = new MenuItem("Trà đào", 49_000, null);
        when(menu.findById(3L)).thenReturn(Optional.of(traDao));
        when(orders.save(any(Order.class))).thenAnswer(goi -> goi.getArgument(0));   // trả lại đúng đơn được lưu

        service.datMon("Mai", List.of(new OrderService.DongDat(3, 2)));

        // ArgumentCaptor: bắt lấy đối tượng mà service đã truyền vào orders.save để kiểm tra kỹ.
        ArgumentCaptor<Order> daLuu = ArgumentCaptor.forClass(Order.class);
        verify(orders).save(daLuu.capture());
        assertThat(daLuu.getValue().getCustomerName()).isEqualTo("Mai");
        assertThat(daLuu.getValue().getLines().get(0).getUnitPrice()).isEqualTo(49_000);
        assertThat(daLuu.getValue().getTotal()).isEqualTo(98_000);
        verify(suKien).publishEvent(any(DonDaDat.class));        // báo "đã đặt" để gửi email sau khi commit
    }

    @Test
    void datMonCoMonKhongTonTaiThiKhongLuuGi() {
        when(menu.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.datMon("Mai", List.of(new OrderService.DongDat(99, 1))))
                .isInstanceOf(MonKhongTonTaiException.class);

        verify(orders, never()).save(any());
        verify(suKien, never()).publishEvent(any());
    }
}
