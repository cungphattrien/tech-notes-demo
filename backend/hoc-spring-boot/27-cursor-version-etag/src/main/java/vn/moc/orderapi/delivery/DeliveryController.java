package vn.moc.orderapi.delivery;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vn.moc.orderapi.EventLogService;

// POST /orders/{orderId}/delivery: create a shipment for an order, write the event "DELIVERY".
// No @Transactional around the call to the outside: do not hold a database connection while waiting for another service.
@RestController
public class DeliveryController {

    public record DeliveryRequest(@NotBlank(message = "A delivery address is required") String address) {
    }

    private final DeliveryService delivery;
    private final EventLogService eventLog;

    public DeliveryController(DeliveryService delivery, EventLogService eventLog) {
        this.delivery = delivery;
        this.eventLog = eventLog;
    }

    @PostMapping("/orders/{orderId}/delivery")
    public Shipment createShipment(@PathVariable long orderId, @Valid @RequestBody DeliveryRequest body) {
        Shipment shipment = delivery.createShipment(orderId, body.address());
        eventLog.log(orderId, "DELIVERY", shipment.shipmentCode() + ", fee " + shipment.shippingFee() + " dong");
        return shipment;
    }
}
