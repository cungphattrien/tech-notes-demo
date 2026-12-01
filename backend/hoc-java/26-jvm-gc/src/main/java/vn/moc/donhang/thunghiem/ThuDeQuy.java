package vn.moc.donhang.thunghiem;

// Mỗi lời gọi method chiếm một khung (frame) trên stack của luồng. Gọi đệ quy không có điểm dừng thì stack đầy.
public class ThuDeQuy {

    static int doSau = 0;

    // Đếm số lớp của một combo lồng combo... nhưng quên điều kiện dừng.
    static int demLop(int lop) {
        doSau = lop;
        return demLop(lop + 1) + 1;
    }

    public static void main(String[] args) {
        try {
            demLop(1);
        } catch (StackOverflowError e) {
            System.out.println("StackOverflowError ở độ sâu " + doSau);
        }
    }
}
