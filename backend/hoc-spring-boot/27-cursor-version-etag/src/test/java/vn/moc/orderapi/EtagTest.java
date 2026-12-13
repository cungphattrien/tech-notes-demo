package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// The ETag of GET /orders/{id}: an unchanged order returns 304 and costs only one single-column SQL statement; a changed order changes the ETag.
@Transactional
@WithMockUser(username = "cashier")
class EtagTest extends IntegrationTestBase {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EntityManager em;

    @Autowired
    EntityManagerFactory emf;

    String fetchEtag(String version) throws Exception {
        var req = get("/orders/3");
        if (version != null) {
            req.header("API-Version", version);
        }
        return mockMvc.perform(req).andExpect(status().isOk()).andReturn().getResponse().getHeader(HttpHeaders.ETAG);
    }

    @Test
    void unchangedOrderReturns304WithOneSqlStatement() throws Exception {
        String etag = fetchEtag(null);
        assertThat(etag).isNotBlank();

        Statistics statistics = emf.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        var kq = mockMvc.perform(get("/orders/3").header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified())
                .andReturn().getResponse();
        assertThat(kq.getContentAsString()).isEmpty();
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);   // selects only updated_at
    }

    @Test
    void changedOrderChangesEtagAndReturnsFullBody() throws Exception {
        String oldEtag = fetchEtag(null);
        mockMvc.perform(patch("/orders/3/lines/4").contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":5}"))
                .andExpect(status().isOk());
        em.flush();

        mockMvc.perform(get("/orders/3").header(HttpHeaders.IF_NONE_MATCH, oldEtag))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ETAG, org.hamcrest.Matchers.not(oldEtag)));
    }

    @Test
    void etagsOfTwoVersionsDiffer() throws Exception {
        String v1 = fetchEtag(null);
        String v2 = fetchEtag("2.0");
        assertThat(v1).isNotEqualTo(v2);
        // sends the ETag of v1 when asking for v2: must not return 304, because the content differs
        mockMvc.perform(get("/orders/3").header("API-Version", "2.0").header(HttpHeaders.IF_NONE_MATCH, v1))
                .andExpect(status().isOk());
    }
}
