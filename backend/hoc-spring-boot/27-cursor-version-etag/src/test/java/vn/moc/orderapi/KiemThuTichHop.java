package vn.moc.orderapi;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

// Lớp cha của MỌI test tích hợp. Spring chỉ dùng lại một context đã dựng khi cấu hình của test giống hệt
// (cùng class cấu hình, cùng properties, cùng @AutoConfigureMockMvc, cùng @MockitoBean...). Mỗi khác biệt nhỏ
// là một context mới, kèm một container PostgreSQL mới. Gom cấu hình về đây: cả bộ test chỉ dựng một lần.
// Đừng thêm properties, @MockitoBean hay @Import riêng ở class con: làm vậy là tách ra một context nữa.
@SpringBootTest(properties = {
        // Đếm số câu SQL (SoCauSqlTest, TimDonTest, PersistenceContextTest). Bật chung cho mọi test để không tách context.
        "spring.jpa.properties.hibernate.generate_statistics=true",
        // ...nhưng tắt dòng log thống kê Hibernate in ra sau mỗi session, kẻo log test dài gấp mấy lần.
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF",
        // Không để việc chạy theo lịch tự chạy giữa lúc test (bài @Scheduled): test gọi thẳng method của job.
        "moc.lich.bat=false",
        // Email giả lập không chờ 2 giây trong test.
        "moc.email.do-tre=0s"})
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, BeanThuNghiem.class})
public abstract class KiemThuTichHop {
}
