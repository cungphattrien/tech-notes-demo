package vn.moc.orderapi.giaohang;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vn.moc.orderapi.NhatKyService;

// POST /orders/{orderId}/giao-hang: tạo chuyến giao cho một đơn, ghi nhật ký "GIAO_HANG".
// Không có @Transactional quanh lời gọi ra ngoài: không giữ một kết nối database suốt lúc chờ dịch vụ khác.
@RestController
public class GiaoHangController {

    public record GiaoHangRequest(@NotBlank(message = "Cần địa chỉ giao") String diaChi) {
    }

    private final DichVuGiaoHang giaoHang;
    private final NhatKyService nhatKy;

    public GiaoHangController(DichVuGiaoHang giaoHang, NhatKyService nhatKy) {
        this.giaoHang = giaoHang;
        this.nhatKy = nhatKy;
    }

    @PostMapping("/orders/{orderId}/giao-hang")
    public ChuyenGiao taoChuyen(@PathVariable long orderId, @Valid @RequestBody GiaoHangRequest body) {
        ChuyenGiao chuyen = giaoHang.taoChuyen(orderId, body.diaChi());
        nhatKy.ghi(orderId, "GIAO_HANG", chuyen.maChuyen() + ", phí " + chuyen.phiShip() + " đồng");
        return chuyen;
    }
}
