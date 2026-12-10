package vn.moc.gioihan;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

/**
 * Cửa sổ cố định: chia thời gian thành các khúc đều nhau (ví dụ 10 giây), mỗi khúc một bộ đếm.
 * INCR là lệnh nguyên tử nên đếm đúng; bộ đếm của khúc cũ tự hết hạn.
 */
public class CuaSoCoDinh implements GioiHan {

    private final StringRedisTemplate redis;
    private final int soLuong;
    private final long cuaSoMs;

    public CuaSoCoDinh(StringRedisTemplate redis, int soLuong, long cuaSoMs) {
        this.redis = redis;
        this.soLuong = soLuong;
        this.cuaSoMs = cuaSoMs;
    }

    @Override
    public KetQua thu(String khoa) {
        long khuc = System.currentTimeMillis() / cuaSoMs;            // đang ở khúc thứ mấy
        String k = "gh:cd:" + khoa + ":" + khuc;
        Long dem = redis.opsForValue().increment(k);
        if (dem != null && dem == 1) {
            redis.expire(k, Duration.ofMillis(cuaSoMs * 2));          // dọn bộ đếm của khúc này sau khi khúc đã qua
        }
        long conLai = (khuc + 1) * cuaSoMs - System.currentTimeMillis();
        boolean cho = dem != null && dem <= soLuong;
        return new KetQua(cho, dem == null ? 0 : dem, cho ? 0 : conLai);
    }
}
