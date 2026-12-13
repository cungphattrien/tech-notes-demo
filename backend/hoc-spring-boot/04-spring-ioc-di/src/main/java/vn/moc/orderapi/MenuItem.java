package vn.moc.orderapi;

// One item on the menu. A record is a short way to declare a class that only holds data.
// price is in dong (an integer), exactly as in backend/DOMAIN.md.
public record MenuItem(long id, String name, long price) {
}
