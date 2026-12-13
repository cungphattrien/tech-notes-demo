package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

// Stop N+1 from coming back: count the SQL statements Hibernate sends for each request.
// If someone removes join fetch or the batch size, the SQL count grows with the number of orders and this test goes red at once.
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
// These APIs need a login (the Spring Security lesson): the test runs as a staff member who is logged in.
@WithMockUser(username = "cashier")
class SqlCountTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EntityManagerFactory emf;

    Statistics statistics;

    @BeforeEach
    void resetStatistics() {
        statistics = emf.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
    }

    @Test
    void viewingOneOrderRunsOneSqlStatement() throws Exception {
        mockMvc.perform(get("/orders/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(2));

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void orderPageDoesNotGrowWithOrderCount() throws Exception {
        mockMvc.perform(get("/orders?size=20")).andExpect(status().isOk());
        long page20 = statistics.getPrepareStatementCount();

        statistics.clear();
        mockMvc.perform(get("/orders?size=100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(100));
        long page100 = statistics.getPrepareStatementCount();

        // 1 statement for the orders, 1 for the count, lines in batches of 20 orders, items in batches of 20 items
        assertThat(page20).isEqualTo(4);
        assertThat(page100).isLessThanOrEqualTo(8);
    }
}
