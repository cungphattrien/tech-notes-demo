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
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// Search orders with several conditions using a Specification, the summary using a projection.
// Sample data V2_1: customer names and statuses rotate, so Hùng always has status PAID; orders with an even id have two items.
@Transactional
@WithMockUser(username = "cashier")
class FindOrdersTest extends IntegrationTestBase {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderRepository orders;

    @Autowired
    EntityManager em;

    @Autowired
    EntityManagerFactory emf;

    @Test
    void searchWithSeveralConditionsAtOnce() throws Exception {
        mockMvc.perform(get("/orders")
                        .param("customer", "Hùng")
                        .param("status", "PAID", "DONE")
                        .param("from", "2026-11-10T00:00")
                        .param("to", "2026-11-12T00:00")
                        .param("item", "1", "3")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(495))
                .andExpect(jsonPath("$.content[0].customerName").value("Hùng"))
                .andExpect(jsonPath("$.content[0].status").value("PAID"));
    }

    @Test
    void filterByTotalWithSubquery() throws Exception {
        mockMvc.perform(get("/orders").param("customer", "Hùng").param("totalFrom", "100000").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].total", everyItem(greaterThanOrEqualTo(100_000))))
                .andExpect(jsonPath("$.content.length()").value(greaterThan(0)));
    }

    @Test
    void nullParameterInJpqlFailsOnPostgres() {
        // The "one statement for every case" way: (:param is null or column = :param). PostgreSQL cannot guess the type of ?.
        assertThatThrownBy(() -> em.createQuery("""
                        select o from Order o
                        where (:customer is null or o.customerName = :customer)
                          and (:from is null or o.createdAt >= :from)""", Order.class)
                .setParameter("customer", null)
                .setParameter("from", null)
                .getResultList())
                .hasMessageContaining("could not determine data type of parameter");
    }

    @Test
    void joinOnLinesBreaksPagesMissingOrdersAndWrongTotals() {
        PageRequest page10 = PageRequest.of(0, 10, Sort.by("id"));

        Page<Order> viaJoin = orders.findAll(OrderSpecs.hasItemViaJoin(List.of(1L, 3L)), page10);
        Page<Order> tableExists = orders.findAll(OrderSpecs.hasOneOfTheItems(List.of(1L, 3L)), page10);

        // An order with both item 1 and item 3 gives two SQL rows; Hibernate merges them in memory, so a page of 10 rows leaves only 8 orders.
        assertThat(viaJoin.getContent()).hasSize(8);
        assertThat(viaJoin.getTotalElements()).isEqualTo(8);   // the first page is not full: Spring Data believes that is everything
        // The real number of orders computed with EXISTS (603 with intact sample data). Do not hardcode 603: other tests sharing the
        // database may have added or changed orders (see the integration test lesson).
        long realOrderCount = orders.count(OrderSpecs.hasOneOfTheItems(List.of(1L, 3L)));
        assertThat(tableExists.getContent()).hasSize(10);
        assertThat(tableExists.getTotalElements()).isEqualTo(realOrderCount);
        // The count statement also counts by SQL row, so it over-counts.
        assertThat(orders.count(OrderSpecs.hasItemViaJoin(List.of(1L, 3L)))).isGreaterThan(realOrderCount);
    }

    @Test
    void fieldNameTypoFailsOnlyAtRuntime() {
        Specification<Order> typo = (root, query, cb) -> cb.equal(root.get("customername"), "Lan");

        assertThatThrownBy(() -> orders.findAll(typo))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasMessageContaining("Could not resolve attribute 'customername'");
    }

    @Test
    void summaryHasNoLinesAndOnlyTwoSqlStatements() throws Exception {
        Statistics statistics = emf.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        mockMvc.perform(get("/orders/summary").param("customer", "Hùng").param("status", "PAID").param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.content[0].customerName").value("Hùng"))
                .andExpect(jsonPath("$.content[0].status").value("PAID"))
                .andExpect(jsonPath("$.content[0].createdAt").exists())
                .andExpect(jsonPath("$.content[0].lines").doesNotExist());

        // 1 statement for the page (only 5 columns of OrderSummary), 1 for the count; none loads the item lines
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
    }

    @Test
    void noConditionReturnsEveryOrder() {
        long all = orders.count();

        assertThat(orders.count(OrderSpecs.by(new OrderSearch(null, null, null, null, null, null, null)))).isEqualTo(all);
    }
}
