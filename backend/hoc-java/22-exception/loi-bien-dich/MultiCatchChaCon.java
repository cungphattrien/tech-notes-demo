// Cố ý không biên dịch được: multi-catch gộp hai lớp có quan hệ cha con.
public class MultiCatchChaCon {
    public static void main(String[] args) {
        try {
            Integer.parseInt("hai");
        } catch (NumberFormatException | IllegalArgumentException e) {   // NumberFormatException là lớp con
            System.out.println("dữ liệu sai");
        }
    }
}
