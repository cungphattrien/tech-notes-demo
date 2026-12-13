package vn.moc.orderapi.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import vn.moc.orderapi.MenuItem;
import vn.moc.orderapi.Order;
import vn.moc.orderapi.OrderLine;

// MapStruct generates DtoMapperImpl at compile time. The item name now follows the relationship line.menuItem,
// with no separate item-name lookup as in earlier lessons.
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DtoMapper {

    MenuItemResponse toResponse(MenuItem item);

    OrderResponse toResponse(Order order);

    // Version 2.0: only total differs, MapStruct matches the other fields by name.
    @Mapping(target = "total", expression = "java(new Money(order.getTotal(), \"VND\"))")
    OrderResponseV2 toResponseV2(Order order);

    @Mapping(target = "menuItemId", source = "menuItem.id")
    @Mapping(target = "name", source = "menuItem.name")
    @Mapping(target = "lineTotal", expression = "java(line.lineTotal())")
    OrderLineResponse toLine(OrderLine line);
}
