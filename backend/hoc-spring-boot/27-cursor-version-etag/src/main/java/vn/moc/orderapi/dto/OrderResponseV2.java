package vn.moc.orderapi.dto;

import java.time.LocalDateTime;
import java.util.List;
import vn.moc.orderapi.OrderStatus;

// Phiên bản 2.0 của đơn hàng. Khác bản 1.0 (OrderResponse) đúng một chỗ: total là {soTien, donVi} chứ không phải số.
public record OrderResponseV2(
        long id,
        String customerName,
        OrderStatus status,
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy,
        List<OrderLineResponse> lines,
        Tien total) {
}
