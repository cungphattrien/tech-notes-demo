package vn.moc.orderapi;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import vn.moc.orderapi.dto.DatMonRequest;
import vn.moc.orderapi.dto.DongDatRequest;
import vn.moc.orderapi.dto.OrderEventResponse;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.dto.OrderResponseV2;

@RestController
public class OrderController {

    // Thân request khi đổi số lượng một dòng.
    public record DoiSoLuongRequest(
            @Positive(message = "Số lượng phải lớn hơn 0") @Max(value = 50, message = "Mỗi dòng tối đa 50 phần") int quantity) {
    }

    // Thân request khi hủy đơn. Cột order_events.note chỉ chứa 200 ký tự.
    public record HuyDonRequest(
            @NotBlank(message = "Cần lý do hủy") @Size(max = 200, message = "Lý do tối đa 200 ký tự") String lyDo) {
    }

    private final OrderService service;
    private final NhatKyService nhatKy;

    public OrderController(OrderService service, NhatKyService nhatKy) {
        this.service = service;
        this.nhatKy = nhatKy;
    }

    // Xem một đơn, phiên bản 1.0: total là số nguyên. Client cũ không gửi header API-Version thì rơi vào đây
    // (spring.mvc.apiversion.default = 1.0). ETag lấy từ thời điểm sửa đơn: đơn không đổi thì trả 304, không dựng response.
    @GetMapping(value = "/orders/{id}", version = "1.0")
    public ResponseEntity<OrderResponse> get(@PathVariable long id, WebRequest request) {
        String etag = etag("1", id);
        if (request.checkNotModified(etag)) {
            return chuaDoi(etag);
        }
        return ResponseEntity.ok().eTag(etag).header(HttpHeaders.VARY, "API-Version").body(service.xemDon(id));
    }

    // Phiên bản 2.0: total là {soTien, donVi}. Version nằm trong ETag vì hai phiên bản là hai nội dung khác nhau.
    @GetMapping(value = "/orders/{id}", version = "2.0")
    public ResponseEntity<OrderResponseV2> getV2(@PathVariable long id, WebRequest request) {
        String etag = etag("2", id);
        if (request.checkNotModified(etag)) {
            return chuaDoi(etag);
        }
        return ResponseEntity.ok().eTag(etag).header(HttpHeaders.VARY, "API-Version").body(service.xemDonV2(id));
    }

    private String etag(String phienBan, long id) {
        LocalDateTime sua = service.thoiDiemSua(id);
        long micro = sua.toEpochSecond(ZoneOffset.UTC) * 1_000_000 + sua.getNano() / 1_000;
        return phienBan + "-" + id + "-" + micro;
    }

    private static <T> ResponseEntity<T> chuaDoi(String etag) {
        return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).header(HttpHeaders.VARY, "API-Version").build();
    }

    // GET /orders/trang?kichCo=20&sau=<con trỏ lấy từ tiepTheo của trang trước>
    @GetMapping("/orders/trang")
    public TrangDon trang(@RequestParam(required = false) String sau,
                          @RequestParam(defaultValue = "20") @Min(1) @Max(100) int kichCo) {
        return service.trangDon(sau, kichCo);
    }

    // GET /orders?khach=Lan&trangThai=PAID&tu=2026-11-20T00:00&mon=3&page=0&size=20&sort=createdAt,desc
    // Mọi tham số đều không bắt buộc (xem DonTimKiem). Record không có annotation: Spring MVC coi là @ModelAttribute.
    @GetMapping("/orders")
    public Page<OrderResponse> list(DonTimKiem tim,
                                    @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.timDon(tim, pageable);
    }

    // Cùng điều kiện với /orders, trả bản tóm tắt không có dòng món: cho màn hình danh sách ở quầy.
    @GetMapping("/orders/tom-tat")
    public Page<DonTomTat> tomTat(DonTimKiem tim,
                                  @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.timTomTat(tim, pageable);
    }

    @ApiResponse(responseCode = "201", description = "Đã tạo đơn; header Location trỏ tới đơn mới")
    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody DatMonRequest don) {
        List<OrderService.DongDat> dongs = don.lines().stream()
                .map(d -> new OrderService.DongDat(d.menuItemId(), d.quantity()))
                .toList();
        OrderResponse moi = service.datMon(don.customerName(), dongs);
        return ResponseEntity.created(URI.create("/orders/" + moi.id())).body(moi);
    }

    @PatchMapping("/orders/{orderId}/lines/{lineId}")
    public OrderResponse doiSoLuong(@PathVariable long orderId, @PathVariable long lineId,
                                    @Valid @RequestBody DoiSoLuongRequest body) {
        return service.doiSoLuong(orderId, lineId, body.quantity());
    }

    // Thân request khi thay toàn bộ dòng món của một đơn.
    public record ThayDongRequest(
            @NotNull(message = "Thiếu danh sách món") @Size(min = 1, max = 20, message = "Một đơn có từ 1 đến 20 dòng món")
            List<@Valid DongDatRequest> lines) {
    }

    @PutMapping("/orders/{orderId}/lines")
    public OrderResponse thayDongMon(@PathVariable long orderId, @Valid @RequestBody ThayDongRequest body) {
        List<OrderService.DongDat> dongs = body.lines().stream()
                .map(d -> new OrderService.DongDat(d.menuItemId(), d.quantity()))
                .toList();
        return service.thayDongMon(orderId, dongs);
    }

    @DeleteMapping("/orders/{orderId}/lines/{lineId}")
    public OrderResponse xoaDong(@PathVariable long orderId, @PathVariable long lineId) {
        return service.xoaDong(orderId, lineId);
    }

    // Hủy đơn; đơn đã trả trước thì hoàn tiền qua cổng thanh toán. Cổng lỗi: 502 và đơn giữ nguyên.
    @PostMapping("/orders/{orderId}/cancel")
    public OrderResponse huyDon(@PathVariable long orderId, @Valid @RequestBody HuyDonRequest body)
            throws ThanhToanException {
        return service.huyDon(orderId, body.lyDo());
    }

    @GetMapping("/orders/{orderId}/events")
    public List<OrderEventResponse> nhatKy(@PathVariable long orderId) {
        return nhatKy.cuaDon(orderId);
    }
}
