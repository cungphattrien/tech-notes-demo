package vn.moc.gioihan;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
class CauHinhGioiHan {

    /** Cách giới hạn mà API dùng: cửa sổ trượt bằng script Lua. */
    @Bean
    GioiHan gioiHan(StringRedisTemplate redis,
                    @Value("${moc.gioi-han.so-luong}") int soLuong,
                    @Value("${moc.gioi-han.cua-so-ms}") long cuaSoMs) {
        return new CuaSoTruot(redis, soLuong, cuaSoMs);
    }
}
