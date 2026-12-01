package vn.moc.orderapi;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

// Các bean chỉ có trong test (bài @Transactional). Trước đây BayTransactionalTest tự @Import class này,
// nên có một context riêng; giờ KiemThuTichHop import cho mọi test, các test khác không dùng tới cũng không sao.
@TestConfiguration(proxyBeanMethods = false)
class BeanThuNghiem {

    @Bean
    BayTransactionalTest.GoiCungClass goiCungClass() {
        return new BayTransactionalTest.GoiCungClass();
    }

    @Bean
    BayTransactionalTest.HuyRoiNuotLoi huyRoiNuotLoi(OrderRepository orders, NhatKyService nhatKy) {
        return new BayTransactionalTest.HuyRoiNuotLoi(orders, nhatKy);
    }
}
