package vn.moc.flashsale;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Cho đúng một khách mua qua từng cách, để xem Hibernate gửi những câu SQL nào. Chỉ chạy với profile "sql". */
@Component
@Profile("sql")
class MotKhach implements ApplicationRunner {

    private final BanHang banHang;
    private final JdbcClient jdbc;

    MotKhach(BanHang banHang, JdbcClient jdbc) {
        this.banHang = banHang;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.sql("TRUNCATE don_hang").update();
        jdbc.sql("UPDATE ton_kho SET so_luong = 10, phien_ban = 0").update();

        System.out.println("--- Cách 1: không khóa");
        banHang.banKhongKhoa("Lan");
        System.out.println("--- Cách 2: khóa bi quan");
        banHang.banKhoaBiQuan("Lan");
        System.out.println("--- Cách 3: khóa lạc quan");
        banHang.banKhoaLacQuan("Lan");
        System.out.println("--- Cách 4: UPDATE có điều kiện");
        banHang.banTruNguyenTu("Lan");
    }
}
