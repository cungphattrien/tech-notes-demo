// Cố ý không biên dịch được: catch lớp cha (Exception) trước lớp con (NumberFormatException).
public class ThuTuCatch {
    public static void main(String[] args) {
        try {
            Integer.parseInt("hai");
        } catch (Exception e) {
            System.out.println("lỗi chung");
        } catch (NumberFormatException e) {          // lớp con đứng sau lớp cha: không bao giờ tới được
            System.out.println("số sai");
        }
    }
}
