package vn.moc.orderapi;

import java.time.LocalDateTime;

// Projection: chỉ những gì màn hình danh sách ở quầy cần, không có các dòng món.
// Interface: Spring Data tự tạo đối tượng cài interface này từ kết quả truy vấn; tên getter khớp tên trường của Order.
public interface DonTomTat {

    Long getId();

    String getCustomerName();

    OrderStatus getStatus();

    LocalDateTime getCreatedAt();

    String getCreatedBy();
}
