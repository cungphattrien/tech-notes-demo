package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// Tìm đơn theo nhiều điều kiện bằng Specification, bản tóm tắt bằng projection.
// Dữ liệu mẫu V2_1: tên khách và trạng thái xoay vòng, nên Hùng luôn có trạng thái PAID; đơn id chẵn có hai món.
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@WithMockUser(username = "thu-ngan")
class TimDonTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderRepository orders;

    @Autowired
    EntityManager em;

    @Autowired
    EntityManagerFactory emf;

    @Test
    void timTheoNhieuDieuKienCungLuc() throws Exception {
        mockMvc.perform(get("/orders")
                        .param("khach", "Hùng")
                        .param("trangThai", "PAID", "DONE")
                        .param("tu", "2026-11-10T00:00")
                        .param("den", "2026-11-12T00:00")
                        .param("mon", "1", "3")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(495))
                .andExpect(jsonPath("$.content[0].customerName").value("Hùng"))
                .andExpect(jsonPath("$.content[0].status").value("PAID"));
    }

    @Test
    void locTheoTongTienBangTruyVanCon() throws Exception {
        mockMvc.perform(get("/orders").param("khach", "Hùng").param("tongTu", "100000").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].total", everyItem(greaterThanOrEqualTo(100_000))))
                .andExpect(jsonPath("$.content.length()").value(greaterThan(0)));
    }

    @Test
    void thamSoNullTrongJpqlLoiTrenPostgres() {
        // Cách "một câu cho mọi trường hợp": (:tham_so is null or cot = :tham_so). PostgreSQL không đoán được kiểu của ?.
        assertThatThrownBy(() -> em.createQuery("""
                        select o from Order o
                        where (:khach is null or o.customerName = :khach)
                          and (:tu is null or o.createdAt >= :tu)""", Order.class)
                .setParameter("khach", null)
                .setParameter("tu", null)
                .getResultList())
                .hasMessageContaining("could not determine data type of parameter");
    }

    @Test
    void joinVaoDongMonLamTrangThieuDonVaTongSai() {
        PageRequest trang10 = PageRequest.of(0, 10, Sort.by("id"));

        Page<Order> bangJoin = orders.findAll(DonSpecs.coMonBangJoin(List.of(1L, 3L)), trang10);
        Page<Order> bangExists = orders.findAll(DonSpecs.coMotTrongCacMon(List.of(1L, 3L)), trang10);

        // Đơn có cả món 1 và món 3 ra hai dòng SQL; Hibernate gộp lại trong bộ nhớ, nên trang 10 dòng chỉ còn 8 đơn.
        assertThat(bangJoin.getContent()).hasSize(8);
        assertThat(bangJoin.getTotalElements()).isEqualTo(8);   // trang đầu chưa đầy: Spring Data tin đó là tất cả
        assertThat(bangExists.getContent()).hasSize(10);
        assertThat(bangExists.getTotalElements()).isEqualTo(603);
        // Câu đếm cũng đếm theo dòng SQL, nên đếm dư.
        assertThat(orders.count(DonSpecs.coMonBangJoin(List.of(1L, 3L)))).isGreaterThan(603);
    }

    @Test
    void goSaiTenTruongChiLoiLucChay() {
        Specification<Order> goSai = (root, query, cb) -> cb.equal(root.get("customername"), "Lan");

        assertThatThrownBy(() -> orders.findAll(goSai))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasMessageContaining("Could not resolve attribute 'customername'");
    }

    @Test
    void banTomTatKhongCoDongMonVaChiHaiCauSql() throws Exception {
        Statistics thongKe = emf.unwrap(SessionFactory.class).getStatistics();
        thongKe.clear();

        mockMvc.perform(get("/orders/tom-tat").param("khach", "Hùng").param("trangThai", "PAID").param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.content[0].customerName").value("Hùng"))
                .andExpect(jsonPath("$.content[0].status").value("PAID"))
                .andExpect(jsonPath("$.content[0].createdAt").exists())
                .andExpect(jsonPath("$.content[0].lines").doesNotExist());

        // 1 câu lấy trang (chỉ 5 cột của DonTomTat), 1 câu đếm; không có câu nào tải dòng món
        assertThat(thongKe.getPrepareStatementCount()).isEqualTo(2);
    }

    @Test
    void khongCoDieuKienNaoLaLayMoiDon() {
        long tatCa = orders.count();

        assertThat(orders.count(DonSpecs.theo(new DonTimKiem(null, null, null, null, null, null, null)))).isEqualTo(tatCa);
    }
}
