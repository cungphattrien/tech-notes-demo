package vn.moc.orderapi;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.moc.orderapi.dto.PlaceOrderRequest;
import vn.moc.orderapi.dto.OrderMapper;
import vn.moc.orderapi.dto.OrderResponse;
import vn.moc.orderapi.errors.NotFoundException;

@RestController
public class OrderController {

    private final OrderService service;
    private final OrderMapper mapper;

    public OrderController(OrderService service, OrderMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderResponse> get(@PathVariable long id) {
        return service.find(id)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new NotFoundException("order", id));
    }

    // GET /orders?customer=Lan&page=0&size=20&sort=createdAt,desc ; every parameter is optional.
    @GetMapping("/orders")
    public Page<OrderResponse> list(@RequestParam(required = false) String customer,
                                    @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return mapper.toResponses(service.findOrders(customer, pageable));
    }

    @ApiResponse(responseCode = "201", description = "Order created; the Location header points to the new order")
    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody PlaceOrderRequest order) {
        List<OrderService.OrderedLine> dongs = order.lines().stream()
                .map(d -> new OrderService.OrderedLine(d.menuItemId(), d.quantity()))
                .toList();
        Order created = service.placeOrder(order.customerName(), dongs);
        return ResponseEntity.created(URI.create("/orders/" + created.getId())).body(mapper.toResponse(created));
    }
}
