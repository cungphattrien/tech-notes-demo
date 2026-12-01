package vn.moc.orderapi.giaohang;

// Dịch vụ giao hàng trả lỗi 5xx (bảo trì, quá tải): lỗi tạm thời, thử lại có thể được.
public class GiaoHangLoiException extends RuntimeException {

    public GiaoHangLoiException(String message) {
        super(message);
    }
}
