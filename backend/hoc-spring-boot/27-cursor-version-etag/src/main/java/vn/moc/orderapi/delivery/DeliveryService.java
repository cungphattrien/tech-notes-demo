package vn.moc.orderapi.delivery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

// Call the external delivery service to create a shipment for an order.
@Service
public class DeliveryService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryService.class);

    // The request body that is sent.
    record ShipmentRequest(long orderId, String address) {
    }

    private final RestClient restClient;

    public DeliveryService(RestClient deliveryRestClient) {
        this.restClient = deliveryRestClient;
    }

    // Retry at most 2 times (3 calls in total) on a TEMPORARY error: 5xx or a network error, timeout (ResourceAccessException).
    // The first retry waits 300 ms, the second waits 600 ms (multiplier 2), so the service has time to recover.
    // A 4xx error (bad data) is not retried: sending the same thing again would still be wrong.
    // Idempotency-Key: the same order always sends the same key. If the last time a shipment was created but the answer was lost
    // (timeout), the service sees the old key and returns the old shipment instead of creating a second one.
    @Retryable(includes = {DeliveryException.class, ResourceAccessException.class},
            maxRetries = 2, delay = 300, multiplier = 2)
    public Shipment createShipment(long orderId, String address) {
        log.info("Calling the delivery service for order {}", orderId);
        return restClient.post()
                .uri("/shipments")
                .header("Idempotency-Key", "order-" + orderId)
                .body(new ShipmentRequest(orderId, address))
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    throw new DeliveryException("The delivery service returned " + response.getStatusCode().value());
                })
                .body(Shipment.class);
    }
}
