package vn.moc.donhang.thunghiem;

import java.util.Arrays;

// Tài nguyên phải đóng sau khi dùng (file, kết nối database, máy in...). Ba cách viết, ba kết quả.
public class ThuDongTaiNguyen {

    // Máy in phiếu giả lập: in() hỏng vì hết giấy; close() có thể hỏng thêm vì kẹt giấy.
    static class MayIn implements AutoCloseable {
        private final boolean ketGiayKhiDong;

        MayIn(boolean ketGiayKhiDong) {
            this.ketGiayKhiDong = ketGiayKhiDong;
            System.out.println("  mở máy in");
        }

        void in(String phieu) {
            throw new IllegalStateException("hết giấy khi in " + phieu);
        }

        @Override
        public void close() {
            System.out.println("  đóng máy in");
            if (ketGiayKhiDong) {
                throw new IllegalStateException("kẹt giấy khi đóng");
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("1) Gọi close() ở cuối khối try:");
        try {
            MayIn may = new MayIn(false);
            may.in("đơn 1");
            may.close();                       // không bao giờ chạy tới dòng này
        } catch (IllegalStateException e) {
            System.out.println("  lỗi: " + e.getMessage());
        }

        System.out.println("2) Đóng trong finally, close() cũng hỏng:");
        try {
            MayIn may = new MayIn(true);
            try {
                may.in("đơn 2");
            } finally {
                may.close();
            }
        } catch (IllegalStateException e) {
            System.out.println("  lỗi: " + e.getMessage() + ", bị nén: " + e.getSuppressed().length);
        }

        System.out.println("3) try-with-resources, close() cũng hỏng:");
        try (MayIn may = new MayIn(true)) {
            may.in("đơn 3");
        } catch (IllegalStateException e) {
            System.out.println("  lỗi: " + e.getMessage() + ", bị nén: "
                    + Arrays.stream(e.getSuppressed()).map(Throwable::getMessage).toList());
        }
    }
}
