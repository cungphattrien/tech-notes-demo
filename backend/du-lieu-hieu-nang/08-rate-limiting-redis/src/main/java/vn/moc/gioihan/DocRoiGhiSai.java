package vn.moc.gioihan;

import org.springframework.data.redis.core.StringRedisTemplate;

/** Cách SAI: đọc bộ đếm, nếu chưa đủ thì tăng. Giữa "đọc" và "tăng" nhiều request kịp chen vào. */
public class DocRoiGhiSai implements GioiHan {

    private final StringRedisTemplate redis;
    private final int soLuong;

    public DocRoiGhiSai(StringRedisTemplate redis, int soLuong) {
        this.redis = redis;
        this.soLuong = soLuong;
    }

    @Override
    public KetQua thu(String khoa) {
        String k = "gh:sai:" + khoa;
        String hienTai = redis.opsForValue().get(k);
        long dem = hienTai == null ? 0 : Long.parseLong(hienTai);
        if (dem >= soLuong) return new KetQua(false, dem, 0);
        redis.opsForValue().increment(k);
        return new KetQua(true, dem + 1, 0);
    }
}
