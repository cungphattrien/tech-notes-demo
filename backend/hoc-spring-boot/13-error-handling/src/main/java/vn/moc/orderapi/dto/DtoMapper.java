package vn.moc.orderapi.dto;

import java.util.Map;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import vn.moc.orderapi.MenuItem;
import vn.moc.orderapi.Order;
import vn.moc.orderapi.OrderLine;

// MapStruct reads this interface at compile time and generates the class DtoMapperImpl (a Spring bean).
// Fields are matched by NAME, not by position. ERROR: any DTO field left unassigned is a compile error.
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DtoMapper {

    MenuItemResponse toResponse(MenuItem item);

    // id, customerName, status, createdAt, total are taken by getter name; lines uses toLine below.
    OrderResponse toResponse(Order order, @Context Map<Long, String> itemName);

    // name and lineTotal are not in OrderLine, so we must say where they come from.
    @Mapping(target = "name", expression = "java(itemName.get(line.menuItemId()))")
    @Mapping(target = "lineTotal", expression = "java(line.quantity() * line.unitPrice())")
    OrderLineResponse toLine(OrderLine line, @Context Map<Long, String> itemName);
}
