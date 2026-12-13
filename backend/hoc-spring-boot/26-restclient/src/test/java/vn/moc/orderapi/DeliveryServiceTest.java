package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.net.SocketTimeoutException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import vn.moc.orderapi.delivery.Shipment;
import vn.moc.orderapi.delivery.DeliveryService;
import vn.moc.orderapi.delivery.DeliveryException;

// Test DeliveryService with a FAKE delivery service built by MockRestServiceServer: no network, no Docker, no port 9090.
// A small Spring context is needed (not @SpringBootTest) because @Retryable works through a proxy: new DeliveryService(...) has no retry.
@SpringJUnitConfig(DeliveryServiceTest.Config.class)
class DeliveryServiceTest {

    private static final String URL = "http://delivery.test/shipments";
    private static final String SHIPMENT_C1 = "{\"shipmentCode\":\"C-1\",\"shippingFee\":18000}";

    @Configuration
    @EnableResilientMethods
    static class Config {

        @Bean
        RestClient.Builder builder() {
            return RestClient.builder();
        }

        // Attach a fake service to the builder BEFORE building the RestClient: every request of the RestClient goes into it.
        @Bean
        MockRestServiceServer fakeService(RestClient.Builder builder) {
            return MockRestServiceServer.bindTo(builder).build();
        }

        @Bean
        RestClient deliveryRestClient(RestClient.Builder builder, MockRestServiceServer fakeService) {
            // the fakeService parameter only makes sure it is created (and attached to the builder) before the build
            return builder.baseUrl("http://delivery.test").build();
        }

        @Bean
        DeliveryService deliveryService(RestClient deliveryRestClient) {
            return new DeliveryService(deliveryRestClient);
        }
    }

    @Autowired
    DeliveryService delivery;

    @Autowired
    MockRestServiceServer fakeService;

    // MockRestServiceServer remembers the expectations of the previous test: reset it before every test.
    @org.junit.jupiter.api.BeforeEach
    void reset() {
        fakeService.reset();
    }

    @Test
    void firstSuccessThenIdempotencyKeyIsSent() {
        fakeService.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Idempotency-Key", "order-3"))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(MediaType.APPLICATION_JSON).body(SHIPMENT_C1));

        Shipment shipment = delivery.createShipment(3, "12 Lý Thường Kiệt");

        assertThat(shipment).isEqualTo(new Shipment("C-1", 18_000));
        fakeService.verify();
    }

    @Test
    void two503ThenSuccessIsRetried() {
        fakeService.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        fakeService.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        fakeService.expect(requestTo(URL))
                .andRespond(withSuccess(SHIPMENT_C1, MediaType.APPLICATION_JSON));

        Shipment shipment = delivery.createShipment(3, "12 Lý Thường Kiệt");

        assertThat(shipment.shipmentCode()).isEqualTo("C-1");
        fakeService.verify();                          // exactly 3 calls: 1 first call and 2 retries
    }

    @Test
    void threeConsecutive503GivesUpAfterThreeCalls() {
        for (int i = 0; i < 3; i++) {
            fakeService.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        }

        assertThatThrownBy(() -> delivery.createShipment(3, "12 Lý Thường Kiệt"))
                .isInstanceOf(DeliveryException.class)
                .hasMessageContaining("503");

        fakeService.verify();                          // there is no fourth call
    }

    @Test
    void error400IsNotRetriedAndResendStillFails() {
        fakeService.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThatThrownBy(() -> delivery.createShipment(3, ""))
                .isInstanceOf(HttpClientErrorException.BadRequest.class);

        fakeService.verify();                          // only 1 call: a second one would turn the test red ("No further requests expected")
    }

    @Test
    void timeoutIsRetriedThenReportsNetworkError() throws IOException {
        for (int i = 0; i < 3; i++) {
            fakeService.expect(requestTo(URL)).andRespond(withException(new SocketTimeoutException("Read timed out")));
        }

        assertThatThrownBy(() -> delivery.createShipment(3, "12 Lý Thường Kiệt"))
                .isInstanceOf(ResourceAccessException.class)
                .hasMessageContaining("Read timed out");

        fakeService.verify();
    }
}
