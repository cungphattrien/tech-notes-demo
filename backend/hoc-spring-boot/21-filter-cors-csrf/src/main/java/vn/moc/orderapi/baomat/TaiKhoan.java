package vn.moc.orderapi.baomat;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// Một tài khoản đăng nhập (bảng users, migration V5).
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TaiKhoan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String passwordHash;              // cột password_hash: "{bcrypt}$2a$10$..."

    private boolean enabled;

    @Enumerated(EnumType.STRING)              // cột role: 'NHAN_VIEN' hoặc 'QUAN_LY' (migration V6)
    private VaiTro role;
}
