package vn.moc.flashsale;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/** Bốn cách bán cái bánh flan. Mỗi phương thức xử lý một khách, mỗi lần thử nằm trong một transaction riêng (mức READ COMMITTED mặc định). */
@Service
public class BanHang {

    public static final String MON = "Bánh flan";
    public static final int SO_LAN_THU_TOI_DA = 5;

    public enum KetQua { THANH_CONG, HET_HANG, BO_CUOC }

    private final TransactionTemplate tx;
    private final TonKhoThoRepository tho;
    private final TonKhoRepository coVersion;
    private final DonHangRepository don;

    /** Số lần phải thử lại vì xung đột phiên bản (chỉ cách 3 dùng). */
    public final AtomicInteger soLanThuLai = new AtomicInteger();

    BanHang(TransactionTemplate tx, TonKhoThoRepository tho, TonKhoRepository coVersion, DonHangRepository don) {
        this.tx = tx;
        this.tho = tho;
        this.coVersion = coVersion;
        this.don = don;
    }

    /** Cách 1: không khóa. Đọc, kiểm tra, đổi số trong bộ nhớ rồi lưu: đúng kiểu "load, sửa, save" của JPA. */
    public KetQua banKhongKhoa(String khach) {
        return tx.execute(status -> {
            TonKhoTho kho = tho.findById(MON).orElseThrow();
            if (kho.getSoLuong() <= 0) return KetQua.HET_HANG;
            kho.setSoLuong(kho.getSoLuong() - 1);   // Hibernate ghi UPDATE ... SET so_luong = <số mới> khi commit
            don.save(new DonHang(khach, MON, 1));
            return KetQua.THANH_CONG;
        });
    }

    /** Cách 2: khóa bi quan. Khóa dòng ngay lúc đọc, nên người đến sau chờ rồi mới đọc được số mới. */
    public KetQua banKhoaBiQuan(String khach) {
        return tx.execute(status -> {
            TonKhoTho kho = tho.khoaDeDoc(MON).orElseThrow();
            if (kho.getSoLuong() <= 0) return KetQua.HET_HANG;
            kho.setSoLuong(kho.getSoLuong() - 1);
            don.save(new DonHang(khach, MON, 1));
            return KetQua.THANH_CONG;
        });
    }

    /** Cách 3: khóa lạc quan bằng @Version. Không khóa gì cả; nếu có người sửa trước thì commit lỗi và ta thử lại từ đầu. */
    public KetQua banKhoaLacQuan(String khach) {
        for (int lan = 1; lan <= SO_LAN_THU_TOI_DA; lan++) {
            try {
                return tx.execute(status -> {
                    TonKho kho = coVersion.findById(MON).orElseThrow();
                    if (kho.getSoLuong() <= 0) return KetQua.HET_HANG;
                    kho.setSoLuong(kho.getSoLuong() - 1);   // UPDATE ... WHERE mon = ? AND phien_ban = ?
                    don.save(new DonHang(khach, MON, 1));
                    return KetQua.THANH_CONG;
                });
            } catch (OptimisticLockingFailureException e) {
                soLanThuLai.incrementAndGet();
                nghiNgauNhien();
            }
        }
        return KetQua.BO_CUOC;
    }

    /** Cách 4: câu UPDATE có điều kiện. Database tự kiểm tra còn hàng và trừ trong một bước. */
    public KetQua banTruNguyenTu(String khach) {
        return tx.execute(status -> {
            if (tho.truMotNeuCon(MON) == 0) return KetQua.HET_HANG;
            don.save(new DonHang(khach, MON, 1));
            return KetQua.THANH_CONG;
        });
    }

    /** Nghỉ 1 đến 5 ms trước khi thử lại, để các luồng không đụng nhau đúng cùng lúc mãi. */
    private static void nghiNgauNhien() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(1, 6));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
