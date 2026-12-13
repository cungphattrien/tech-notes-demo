package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vn.moc.orderapi.security.SecurityConfig;
import vn.moc.orderapi.security.SecurityErrorHandler;
import vn.moc.orderapi.dto.OrderLineResponse;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.errors.NotFoundException;

// A slice test: builds only the web part (OrderController, GlobalExceptionHandler, filters, Jackson, Spring Security),
// no JPA, no database, no Docker. The service is a mock (@MockitoBean): each test says what the service returns.
// @Import: SecurityConfig is a @Configuration and @WebMvcTest does not scan it; without this line the test runs with
// the default Spring Boot security configuration (HTTP Basic), not the real configuration of order-api.
@WebMvcTest(OrderController.class)
@Import({SecurityConfig.class, SecurityErrorHandler.class})
class OrderControllerWebTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    OrderService service;

    @MockitoBean
    EventLogService eventLog;

    // The filter chain needs a JwtDecoder to be built; the test uses jwt() so the decoder is never called.
    @MockitoBean
    JwtDecoder jwtDecoder;

    static OrderResponse sampleOrder() {
        return new OrderResponse(7, "Lan", OrderStatus.NEW, LocalDateTime.of(2026, 12, 12, 8, 0), "cashier",
                LocalDateTime.of(2026, 12, 12, 8, 0), "cashier",
                List.of(new OrderLineResponse(11, 3, "Trà đào", 2, 45_000, 90_000)), 90_000);
    }

    @Test
    void noTokenGives401WithProblemDetail() throws Exception {
        mockMvc.perform(get("/orders/7"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Bearer")))
                .andExpect(jsonPath("$.title").value("Login required"));

        verify(service, never()).viewOrder(7L);
    }

    @Test
    void viewOrderReturnsJsonFromService() throws Exception {
        when(service.modifiedAt(7L)).thenReturn(LocalDateTime.of(2026, 12, 12, 8, 0));   // the controller fetches the ETag first
        when(service.viewOrder(7L)).thenReturn(sampleOrder());

        mockMvc.perform(get("/orders/7").with(jwt().jwt(t -> t.subject("cashier"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Lan"))
                .andExpect(jsonPath("$.lines[0].name").value("Trà đào"))
                .andExpect(jsonPath("$.total").value(90_000));
    }

    @Test
    void missingOrderGives404WithProblemDetail() throws Exception {
        when(service.modifiedAt(99L)).thenThrow(new NotFoundException("order", 99));   // 404 now arises at the step that fetches the ETag

        mockMvc.perform(get("/orders/99").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Not found order code 99"));
    }

    @Test
    void placeOrderWithoutItemsGives400AndSkipsService() throws Exception {
        mockMvc.perform(post("/orders").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Lan\",\"lines\":[]}"))
                .andExpect(status().isBadRequest());

        verify(service, never()).placeOrder(anyString(), anyList());
    }

    @Test
    void searchParametersAreCollectedIntoOrderSearch() throws Exception {
        when(service.findOrders(any(), any())).thenReturn(new PageImpl<>(List.of(sampleOrder())));

        mockMvc.perform(get("/orders").with(jwt())
                        .param("customer", "Lan")
                        .param("status", "PAID", "DONE")
                        .param("from", "2026-12-12T00:00")
                        .param("item", "1", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(7));

        ArgumentCaptor<OrderSearch> search = ArgumentCaptor.forClass(OrderSearch.class);
        ArgumentCaptor<Pageable> page = ArgumentCaptor.forClass(Pageable.class);
        verify(service).findOrders(search.capture(), page.capture());
        assertThat(search.getValue().customer()).isEqualTo("Lan");
        assertThat(search.getValue().status()).containsExactly(OrderStatus.PAID, OrderStatus.DONE);
        assertThat(search.getValue().from()).isEqualTo(LocalDateTime.of(2026, 12, 12, 0, 0));
        assertThat(search.getValue().to()).isNull();
        assertThat(search.getValue().item()).containsExactly(1L, 3L);
        assertThat(page.getValue().getPageSize()).isEqualTo(20);               // default of @PageableDefault
        assertThat(page.getValue().getSort().toString()).isEqualTo("id: DESC");
    }

    @Test
    void badDateFormatGives400NamingTheField() throws Exception {
        mockMvc.perform(get("/orders").with(jwt()).param("from", "12/12/2026"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("from"));

        verify(service, never()).findOrders(any(), any());
    }
}
