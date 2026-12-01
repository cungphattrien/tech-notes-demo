package vn.moc.donhang;

import java.util.EnumSet;
import java.util.Set;

// Trạng thái đơn (tên theo backend/DOMAIN.md). Enum: tập giá trị CỐ ĐỊNH, trình biên dịch biết hết,
// gõ nhầm là lỗi biên dịch chứ không phải một chuỗi lạ lọt vào hệ thống.
public enum OrderStatus {
    NEW("Mới"),
    PAID("Đã trả tiền"),
    DONE("Đã xong"),
    CANCELLED("Đã hủy");

    // Enum cũng có trường, constructor và method như một class.
    private final String moTa;

    OrderStatus(String moTa) {
        this.moTa = moTa;
    }

    public String moTa() {
        return moTa;
    }

    // Trạng thái được phép chuyển tới. Switch expression trên enum: thiếu một trường hợp là lỗi biên dịch.
    // EnumSet: Set chuyên cho enum, gọn và nhanh, duyệt theo thứ tự khai báo.
    public Set<OrderStatus> tiepTheo() {
        return switch (this) {
            case NEW -> EnumSet.of(PAID, CANCELLED);
            case PAID -> EnumSet.of(DONE, CANCELLED);
            case DONE, CANCELLED -> EnumSet.noneOf(OrderStatus.class);   // đã xong hoặc đã hủy thì không đổi nữa
        };
    }

    // Đơn đã thu tiền: tính vào doanh thu. Đơn mới chưa trả, đơn đã hủy thì không tính.
    public boolean daThuTien() {
        return this == PAID || this == DONE;
    }

    public boolean coTheChuyenSang(OrderStatus moi) {
        return tiepTheo().contains(moi);
    }
}
