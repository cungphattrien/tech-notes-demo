package vn.moc.orderapi.dto;

import vn.moc.orderapi.MenuItem;

// The JSON shape of an item that the API returns. Changing the entity does not change this.
public record MenuItemResponse(long id, String name, long price, String description) {

    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(item.getId(), item.getName(), item.getPrice(), item.getDescription());
    }
}
