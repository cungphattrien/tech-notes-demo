package vn.moc.donhang.thunghiem;

// Bản đầu tiên của trạng thái đơn: một chuỗi. Luật "đơn đã xong hoặc đã hủy thì không hủy được nữa"
// viết bằng equals. Dữ liệu đến từ nhiều nơi: ứng dụng, quầy thu ngân, file nhập tay.
public class TrangThaiBangChuoi {

    static boolean huyDuoc(String trangThai) {
        return !trangThai.equals("DONE") && !trangThai.equals("CANCELLED");
    }

    public static void main(String[] args) {
        String[] tuCacNoi = {"NEW", "DONE", "done", "DONE ", "Đã xong", "CANCELED"};
        for (String t : tuCacNoi) {
            System.out.printf("[%s] hủy được? %b%n", t, huyDuoc(t));
        }
    }
}
