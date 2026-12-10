package vn.moc.gioihan;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/** Cửa sổ trượt: đếm số request trong khoảng cuaSoMs gần nhất, tính từ bây giờ lùi về trước. Logic nằm trong script Lua. */
public class CuaSoTruot implements GioiHan {

    private final StringRedisTemplate redis;
    private final int soLuong;
    private final long cuaSoMs;
    private final DefaultRedisScript<List> script;

    @SuppressWarnings("rawtypes")
    public CuaSoTruot(StringRedisTemplate redis, int soLuong, long cuaSoMs) {
        this.redis = redis;
        this.soLuong = soLuong;
        this.cuaSoMs = cuaSoMs;
        // Nạp nội dung script MỘT LẦN vào chuỗi. Nếu dùng setLocation(...) thì Spring kiểm tra thời gian sửa file ở mỗi lần gọi.
        this.script = new DefaultRedisScript<>(docScript(), List.class);
    }

    private static String docScript() {
        try {
            return new String(new ClassPathResource("scripts/cua-so-truot.lua").getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public KetQua thu(String khoa) {
        List<?> kq = redis.execute(script, List.of("gh:truot:" + khoa),
                String.valueOf(cuaSoMs), String.valueOf(soLuong), UUID.randomUUID().toString());
        return new KetQua(((Number) kq.get(0)).longValue() == 1, ((Number) kq.get(1)).longValue(), ((Number) kq.get(2)).longValue());
    }
}
