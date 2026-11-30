import vn.moc.donhang.MonBanChay;

// Biên dịch tay để xem lỗi: javac -cp ../target/classes -d ../target/loi SuaRecord.java
public class SuaRecord {

    public static void main(String[] args) {
        MonBanChay mon = new MonBanChay("Trà đào", 3);
        mon.soLuong = 4;
    }
}
