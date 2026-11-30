package vn.moc.donhang;

// Một dòng trong file đơn cuối ca không đọc được thành đơn hàng.
// Checked exception (kế thừa Exception, không phải RuntimeException): ai gọi docDong(...) đều BỊ trình biên dịch
// bắt phải xử lý, vì file do người gõ tay và dòng sai là chuyện chắc chắn sẽ xảy ra, không phải lỗi lập trình.
public class DongDonLoiException extends Exception {

    private final int soDong;
    private final String noiDung;

    public DongDonLoiException(int soDong, String noiDung, String lyDo) {
        this(soDong, noiDung, lyDo, null);
    }

    // cause: exception gốc (NumberFormatException, IllegalArgumentException...). Giữ lại để stack trace có
    // phần "Caused by", người sửa lỗi thấy được chỗ sai thật, không chỉ thấy câu thông báo của mình.
    public DongDonLoiException(int soDong, String noiDung, String lyDo, Throwable cause) {
        super("Dòng " + soDong + ": " + lyDo, cause);
        this.soDong = soDong;
        this.noiDung = noiDung;
    }

    public int getSoDong() {
        return soDong;
    }

    public String getNoiDung() {
        return noiDung;
    }
}
