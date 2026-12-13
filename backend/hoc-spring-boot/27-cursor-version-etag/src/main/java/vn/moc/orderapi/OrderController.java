package vn.moc.orderapi;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import vn.moc.orderapi.dto.PlaceOrderRequest;
import vn.moc.orderapi.dto.OrderLineRequest;
import vn.moc.orderapi.dto.OrderEventResponse;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.dto.OrderResponseV2;

@RestController
public class OrderController {

    // Request body when changing the quantity of one line.
    public record ChangeQuantityRequest(
            @Positive(message = "Quantity must be greater than 0") @Max(value = 50, message = "At most 50 per line") int quantity) {
    }

    // Request body when cancelling an order. The order_events.note column holds only 200 characters.
    public record CancelOrderRequest(
            @NotBlank(message = "A cancellation reason is required") @Size(max = 200, message = "The reason is at most 200 characters") String reason) {
    }

    private final OrderService service;
    private final EventLogService eventLog;

    public OrderController(OrderService service, EventLogService eventLog) {
        this.service = service;
        this.eventLog = eventLog;
    }

    // View one order, version 1.0: total is an integer. An old client that sends no API-Version header falls in here
    // (spring.mvc.apiversion.default = 1.0). The ETag comes from the modification time of the order: an unchanged order returns 304 and no response is built.
    @GetMapping(value = "/orders/{id}", version = "1.0")
    public ResponseEntity<OrderResponse> get(@PathVariable long id, WebRequest request) {
        String etag = etag("1", id);
        if (request.checkNotModified(etag)) {
            return notModified(etag);
        }
        return ResponseEntity.ok().eTag(etag).header(HttpHeaders.VARY, "API-Version").body(service.viewOrder(id));
    }

    // Version 2.0: total is {amount, unit}. The version is part of the ETag because the two versions are two different contents.
    @GetMapping(value = "/orders/{id}", version = "2.0")
    public ResponseEntity<OrderResponseV2> getV2(@PathVariable long id, WebRequest request) {
        String etag = etag("2", id);
        if (request.checkNotModified(etag)) {
            return notModified(etag);
        }
        return ResponseEntity.ok().eTag(etag).header(HttpHeaders.VARY, "API-Version").body(service.viewOrderV2(id));
    }

    private String etag(String version, long id) {
        LocalDateTime modifiedAt = service.modifiedAt(id);
        long micro = modifiedAt.toEpochSecond(ZoneOffset.UTC) * 1_000_000 + modifiedAt.getNano() / 1_000;
        return version + "-" + id + "-" + micro;
    }

    private static <T> ResponseEntity<T> notModified(String etag) {
        return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).header(HttpHeaders.VARY, "API-Version").build();
    }

    // GET /orders/page?size=20&after=<cursor taken from next of the previous page>
    @GetMapping("/orders/page")
    public OrderPage page(@RequestParam(required = false) String after,
                          @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.orderPage(after, size);
    }

    // GET /orders?customer=Lan&status=PAID&tu=2026-11-20T00:00&mon=3&page=0&size=20&sort=createdAt,desc
    // Every parameter is optional (see OrderSearch). A record with no annotation: Spring MVC treats it as @ModelAttribute.
    @GetMapping("/orders")
    public Page<OrderResponse> list(OrderSearch search,
                                    @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.findOrders(search, pageable);
    }

    // The same conditions as /orders, returning a summary without item lines: for the list screen at the counter.
    @GetMapping("/orders/summary")
    public Page<OrderSummary> summary(OrderSearch search,
                                  @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.findSummary(search, pageable);
    }

    @ApiResponse(responseCode = "201", description = "Order created; the Location header points to the new order")
    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody PlaceOrderRequest order) {
        List<OrderService.OrderedLine> dongs = order.lines().stream()
                .map(d -> new OrderService.OrderedLine(d.menuItemId(), d.quantity()))
                .toList();
        OrderResponse created = service.placeOrder(order.customerName(), dongs);
        return ResponseEntity.created(URI.create("/orders/" + created.id())).body(created);
    }

    @PatchMapping("/orders/{orderId}/lines/{lineId}")
    public OrderResponse changeQuantity(@PathVariable long orderId, @PathVariable long lineId,
                                    @Valid @RequestBody ChangeQuantityRequest body) {
        return service.changeQuantity(orderId, lineId, body.quantity());
    }

    // Request body when replacing all the lines of an order.
    public record ReplaceLinesRequest(
            @NotNull(message = "The item list is missing") @Size(min = 1, max = 20, message = "An order has from 1 to 20 item lines")
            List<@Valid OrderLineRequest> lines) {
    }

    @PutMapping("/orders/{orderId}/lines")
    public OrderResponse replaceLines(@PathVariable long orderId, @Valid @RequestBody ReplaceLinesRequest body) {
        List<OrderService.OrderedLine> dongs = body.lines().stream()
                .map(d -> new OrderService.OrderedLine(d.menuItemId(), d.quantity()))
                .toList();
        return service.replaceLines(orderId, dongs);
    }

    @DeleteMapping("/orders/{orderId}/lines/{lineId}")
    public OrderResponse deleteLine(@PathVariable long orderId, @PathVariable long lineId) {
        return service.deleteLine(orderId, lineId);
    }

    // Cancel an order; a prepaid order is refunded through the payment gateway. Gateway error: 502 and the order stays as it was.
    @PostMapping("/orders/{orderId}/cancel")
    public OrderResponse cancelOrder(@PathVariable long orderId, @Valid @RequestBody CancelOrderRequest body)
            throws PaymentException {
        return service.cancelOrder(orderId, body.reason());
    }

    @GetMapping("/orders/{orderId}/events")
    public List<OrderEventResponse> eventLog(@PathVariable long orderId) {
        return eventLog.ofOrder(orderId);
    }
}
