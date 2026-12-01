package vn.moc.orderapi;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.moc.orderapi.doluong.DoThoiGian;
import vn.moc.orderapi.dto.DtoMapper;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.dto.OrderResponseV2;
import org.springframework.context.ApplicationEventPublisher;
import vn.moc.orderapi.email.DonDaDat;
import vn.moc.orderapi.loi.KhongTimThayException;
import vn.moc.orderapi.loi.MonKhongTonTaiException;

@Service
public class OrderService {

    // Một dòng trong yêu cầu đặt món: món nào, bao nhiêu ly.
    public record DongDat(long menuItemId, int quantity) {
    }

    private final OrderRepository orders;
    private final MenuRepository menu;
    private final DtoMapper dto;
    private final NhatKyService nhatKy;
    private final CongThanhToan thanhToan;
    private final ApplicationEventPublisher suKien;

    public OrderService(OrderRepository orders, MenuRepository menu, DtoMapper dto,
                        NhatKyService nhatKy, CongThanhToan thanhToan, ApplicationEventPublisher suKien) {
        this.suKien = suKien;
        this.orders = orders;
        this.menu = menu;
        this.dto = dto;
        this.nhatKy = nhatKy;
        this.thanhToan = thanhToan;
    }

    // Đọc và chuyển sang DTO TRONG cùng một transaction: các quan hệ LAZY được tải ở đây,
    // trước khi transaction đóng. Controller chỉ nhận DTO, không đụng tới entity.
    @Transactional(readOnly = true)
    public OrderResponse xemDon(long id) {
        return dto.toResponse(timDon(id));
    }

    // Phiên bản 2.0 của "xem đơn" (total có đơn vị).
    @Transactional(readOnly = true)
    public OrderResponseV2 xemDonV2(long id) {
        return dto.toResponseV2(timDon(id));
    }

    // Thời điểm sửa gần nhất của đơn, một câu SQL một cột. Dùng làm ETag: đơn không đổi thì khỏi dựng lại response.
    @Transactional(readOnly = true)
    public LocalDateTime thoiDiemSua(long id) {
        return orders.thoiDiemSua(id).orElseThrow(() -> new KhongTimThayException("đơn", id));
    }

    // Phân trang theo con trỏ: đọc thêm một đơn so với kichCo để biết còn trang sau hay không.
    @Transactional(readOnly = true)
    public TrangDon trangDon(String sau, int kichCo) {
        Limit gioiHan = Limit.of(kichCo + 1);
        List<DonTomTat> don = sau == null
                ? orders.findAllByOrderByIdDesc(gioiHan)
                : orders.findByIdLessThanOrderByIdDesc(ConTro.giaiMa(sau), gioiHan);
        if (don.size() <= kichCo) {
            return new TrangDon(don, null);
        }
        List<DonTomTat> trang = don.subList(0, kichCo);
        return new TrangDon(trang, ConTro.ma(trang.get(kichCo - 1).getId()));
    }

    // Tìm đơn theo mọi điều kiện người dùng nhập (DonSpecs ghép chúng lại), có phân trang.
    @Transactional(readOnly = true)
    public Page<OrderResponse> timDon(DonTimKiem tim, Pageable pageable) {
        return orders.findAll(DonSpecs.theo(tim), pageable).map(dto::toResponse);
    }

    // Cùng điều kiện, nhưng trả bản tóm tắt (projection), không tải các dòng món.
    @Transactional(readOnly = true)
    public Page<DonTomTat> timTomTat(DonTimKiem tim, Pageable pageable) {
        return orders.findBy(DonSpecs.theo(tim), q -> q.as(DonTomTat.class).page(pageable));
    }

    // Lấy giá hiện tại của từng món làm unitPrice, rồi lưu đơn cùng các dòng trong một transaction.
    @DoThoiGian
    @Transactional
    public OrderResponse datMon(String customerName, List<DongDat> dongs) {
        Order don = new Order(customerName);
        for (DongDat d : dongs) {
            MenuItem mon = menu.findById(d.menuItemId())
                    .orElseThrow(() -> new MonKhongTonTaiException(d.menuItemId()));
            don.themMon(mon, d.quantity());
        }
        OrderResponse moi = dto.toResponse(orders.save(don));
        // Không gửi email ở đây: transaction chưa commit. Chỉ báo "đã đặt"; GuiEmailKhiDatDon gửi sau khi commit.
        suKien.publishEvent(new DonDaDat(moi.id()));
        return moi;
    }

    @Transactional
    public OrderResponse doiSoLuong(long orderId, long lineId, int quantity) {
        Order don = timDon(orderId);
        don.doiSoLuong(lineId, quantity);
        return dtoSauFlush(don);
    }

    @Transactional
    public OrderResponse xoaDong(long orderId, long lineId) {
        Order don = timDon(orderId);
        don.xoaDong(lineId);
        return dtoSauFlush(don);
    }

    // Thay toàn bộ dòng món của đơn (PUT). Hai lần flush có chủ ý, xem bài persistence context:
    // 1) sau khi bỏ dòng cũ: ép Hibernate chạy DELETE ngay, trước khi thêm dòng mới cùng món,
    //    vì khi flush, Hibernate chạy INSERT trước DELETE và sẽ vấp ràng buộc UNIQUE (order_id, menu_item_id).
    // 2) sau khi thêm dòng mới: để dòng mới có id trước khi dựng DTO trả về.
    @DoThoiGian
    @Transactional
    public OrderResponse thayDongMon(long orderId, List<DongDat> dongs) {
        Order don = timDon(orderId);
        don.xoaHetDong();
        orders.flush();
        for (DongDat d : dongs) {
            MenuItem mon = menu.findById(d.menuItemId())
                    .orElseThrow(() -> new MonKhongTonTaiException(d.menuItemId()));
            don.themMon(mon, d.quantity());
        }
        orders.flush();
        return dto.toResponse(don);
    }

    // Hủy đơn; đơn đã trả trước (PAID) thì hoàn tiền. Ba quyết định về transaction, xem bài @Transactional:
    // 1) rollbackFor: ThanhToanException là checked exception, mặc định Spring KHÔNG rollback với loại này.
    //    Thiếu nó, cổng lỗi trả 502 mà đơn vẫn bị hủy (đã commit).
    // 2) Nhật ký "HUY" và "HOAN_TIEN" ghi bằng REQUIRED: cùng sống, cùng chết với việc hủy.
    // 3) Nhật ký "HOAN_TIEN_LOI" ghi bằng REQUIRES_NEW để còn lại sau rollback. Method đó phải nằm ở
    //    bean KHÁC (NhatKyService): gọi một method cùng class thì không qua proxy, @Transactional bị bỏ qua.
    // Giới hạn: nếu hoàn tiền xong mà commit lỗi, tiền đã hoàn nhưng đơn chưa hủy. Transaction database
    // không bao được một lời gọi ra hệ thống ngoài; chặng microservices sẽ bàn cách xử lý (outbox, saga).
    @DoThoiGian
    @Transactional(rollbackFor = ThanhToanException.class)
    public OrderResponse huyDon(long orderId, String lyDo) throws ThanhToanException {
        Order don = timDon(orderId);
        boolean daTraTruoc = don.getStatus() == OrderStatus.PAID;
        don.huy();
        nhatKy.ghi(orderId, "HUY", lyDo);
        if (daTraTruoc) {
            try {
                thanhToan.hoanTien(orderId, don.getTotal());
            } catch (ThanhToanException e) {
                nhatKy.ghiDocLap(orderId, "HOAN_TIEN_LOI", e.getMessage());   // REQUIRES_NEW, ở bean khác
                throw e;
            }
            nhatKy.ghi(orderId, "HOAN_TIEN", don.getTotal() + " đồng");
        }
        return dtoSauFlush(don);
    }

    // Auditing điền updatedAt, updatedBy ngay trước câu UPDATE, tức là lúc flush (thường là lúc commit).
    // Dựng DTO trước flush thì response mang giá trị cũ (người sửa trước), dù database đã lưu đúng.
    // flush() ở đây: UPDATE chạy ngay, auditing đã điền xong rồi mới chuyển sang DTO.
    private OrderResponse dtoSauFlush(Order don) {
        orders.flush();
        return dto.toResponse(don);
    }

    private Order timDon(long id) {
        return orders.timDayDu(id).orElseThrow(() -> new KhongTimThayException("đơn", id));
    }
}
