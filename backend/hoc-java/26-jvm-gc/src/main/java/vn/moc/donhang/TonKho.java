package vn.moc.donhang;

import java.util.HashMap;
import java.util.Map;

// Số phần còn lại của những món bán giới hạn trong ngày (bánh làm sẵn, ly trà đào mùa).
// Nhiều luồng (quầy thu ngân, trang đặt món) gọi layMot cùng lúc. "Kiểm còn không, rồi trừ đi một" phải là
// MỘT bước không ai chen vào được: synchronized bảo đảm tại mỗi lúc chỉ một luồng ở trong method của đối tượng này.
public class TonKho {

    private final Map<String, Integer> conLai = new HashMap<>();

    public synchronized void nhap(String maMon, int soPhan) {
        conLai.merge(maMon, soPhan, Integer::sum);
    }

    // true: đã lấy được một phần; false: hết món (hoặc món không bán giới hạn).
    public synchronized boolean layMot(String maMon) {
        int con = conLai.getOrDefault(maMon, 0);
        if (con <= 0) {
            return false;
        }
        conLai.put(maMon, con - 1);
        return true;
    }

    public synchronized int con(String maMon) {
        return conLai.getOrDefault(maMon, 0);
    }
}
