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

// The part MapStruct cannot do for us: look up item names for the whole page with ONE findAllById.
// Field mapping is left to DtoMapper.
@Component
public class OrderMapper {

    private final MenuRepository menu;
    private final DtoMapper dto;

    public OrderMapper(MenuRepository menu, DtoMapper dto) {
        this.menu = menu;
        this.dto = dto;
    }

    public OrderResponse toResponse(Order order) {
        return dto.toResponse(order, itemName(List.of(order)));
    }

    public Page<OrderResponse> toResponses(Page<Order> page) {
        Map<Long, String> ten = itemName(page.getContent());
        return page.map(order -> dto.toResponse(order, ten));
    }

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
