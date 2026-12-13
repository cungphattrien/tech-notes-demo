package vn.moc.orderapi.dto;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import vn.moc.orderapi.MenuItem;
import vn.moc.orderapi.MenuRepository;
import vn.moc.orderapi.Order;
import vn.moc.orderapi.OrderLine;

// Convert the Order entity to OrderResponse. Item names come from ONE SQL statement for the whole page, not one per line.
@Component
public class OrderMapper {

    private final MenuRepository menu;

    public OrderMapper(MenuRepository menu) {
        this.menu = menu;
    }

    public OrderResponse toResponse(Order order) {
        return toResponse(order, itemName(List.of(order)));
    }

    public Page<OrderResponse> toResponses(Page<Order> page) {
        Map<Long, String> ten = itemName(page.getContent());
        return page.map(order -> toResponse(order, ten));
    }

    private OrderResponse toResponse(Order order, Map<Long, String> ten) {
        List<OrderLineResponse> dongs = order.getLines().stream()
                .map(d -> new OrderLineResponse(d.menuItemId(), ten.get(d.menuItemId()), d.quantity(),
                        d.unitPrice(), d.quantity() * d.unitPrice()))
                .toList();
        return new OrderResponse(order.getId(), order.getCustomerName(), order.getStatus(), order.getCreatedAt(),
                dongs, order.getTotal());
    }

    // Gather the item codes of all lines in the orders, then look up names with findAllById (one SELECT ... WHERE id IN (...)).
    private Map<Long, String> itemName(List<Order> dons) {
        Set<Long> ids = new HashSet<>();
        for (Order order : dons) {
            for (OrderLine d : order.getLines()) {
                ids.add(d.menuItemId());
            }
        }
        Map<Long, String> ten = new HashMap<>();
        for (MenuItem item : menu.findAllById(ids)) {
            ten.put(item.getId(), item.getName());
        }
        return ten;
    }
}
