package vn.moc.orderapi.baomat;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cầu nối giữa bảng users và Spring Security: khi có người đăng nhập, Spring hỏi service này
// "tài khoản tên X có mật khẩu băm nào, còn hoạt động không?". Việc so mật khẩu do Spring làm.
@Service
public class TaiKhoanService implements UserDetailsService {

    private final TaiKhoanRepository taiKhoan;

    public TaiKhoanService(TaiKhoanRepository taiKhoan) {
        this.taiKhoan = taiKhoan;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        TaiKhoan tk = taiKhoan.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không có tài khoản " + username));
        return User.withUsername(tk.getUsername())
                .password(tk.getPasswordHash())
                .disabled(!tk.isEnabled())
                .roles(tk.getRole().name())           // thành quyền "ROLE_QUAN_LY" hoặc "ROLE_NHAN_VIEN"
                .build();
    }
}
