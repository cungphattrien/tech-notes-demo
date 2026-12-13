package vn.moc.orderapi.dto;

// The JSON shape of an item that the API returns. Converted from the entity by DtoMapper (MapStruct).
public record MenuItemResponse(long id, String name, long price, String description) {
}
