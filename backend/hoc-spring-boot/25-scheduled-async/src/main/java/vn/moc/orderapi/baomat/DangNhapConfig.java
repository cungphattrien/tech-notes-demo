package vn.moc.orderapi.baomat;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

// Đăng nhập bằng tên và mật khẩu: cần TaiKhoanService, tức là cần database. Tách khỏi BaoMatConfig (xem bài unit test).
@Configuration
public class DangNhapConfig {

    // "{bcrypt}$2a$10$...": tiền tố cho biết thuật toán, nên về sau đổi thuật toán mà mật khẩu cũ vẫn kiểm được.
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // Dùng cho POST /auth/login: tải tài khoản qua TaiKhoanService, so mật khẩu bằng PasswordEncoder.
    @Bean
    AuthenticationManager authenticationManager(TaiKhoanService taiKhoan, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(taiKhoan);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
