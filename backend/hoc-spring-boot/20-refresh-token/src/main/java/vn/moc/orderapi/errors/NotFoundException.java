package vn.moc.orderapi.errors;

// Look up by an id in the path that does not exist: GET /orders/99999, PUT /menu/99... Returns 404.
public class NotFoundException extends RuntimeException {

    public NotFoundException(String kind, long id) {
        super("Not found " + kind + " code " + id);
    }
}
