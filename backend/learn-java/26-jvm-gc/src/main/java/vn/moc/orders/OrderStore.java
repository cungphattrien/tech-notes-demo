package vn.moc.orders;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

// Save the order book to a JSON file and read it back. Convert Order <-> OrderJson here, Jackson only works with records.
public class OrderStore {

    // The JsonMapper is created once and reused: creating a new one on every call is expensive. It is safe to use from several threads.
    // INDENT_OUTPUT: line breaks and indentation, so a person opening the file can read it.
    private final JsonMapper mapper = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build();

    // Safe write: write everything to a temp file in the same folder, then rename it to the real file.
    // An error halfway (an exception, a power cut) only breaks the temp file; the old file stays intact.
    public void write(List<Order> order, Path file) throws IOException {
        Path dir = file.toAbsolutePath().getParent();
        Files.createDirectories(dir);                       // also creates the folder tree if it does not exist
        Path tmp = Files.createTempFile(dir, file.getFileName().toString(), ".tmp");
        try {
            String json = mapper.writeValueAsString(order.stream().map(OrderStore::toJson).toList());
            Files.writeString(tmp, json);                       // UTF-8 by default
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(tmp);                          // on success tmp has become the real file
        }
    }

    // Read it back. IOException: the file cannot be read. JacksonException (unchecked in Jackson 3): the file is not JSON
    // of the right shape. Both go up to the caller to decide.
    public List<Order> doc(Path file) throws IOException {
        String json = Files.readString(file);
        List<OrderJson> list = mapper.readValue(json, new TypeReference<List<OrderJson>>() { });
        List<Order> result = new ArrayList<>();
        for (OrderJson d : list) {
            result.add(fromJson(d));
        }
        return result;
    }

    public static OrderJson toJson(Order order) {
        List<LineJson> lines = order.getLines().stream()
                .map(ln -> new LineJson(ln.getCode(), ln.getItemName(), ln.getQuantity(), ln.getUnitPrice(), ln.isDiscountable()))
                .toList();
        return new OrderJson(order.getCustomerName(), order.getStatus(), order.getDeliveryAddress(), order.getPhone(),
                order.getNote(), lines, order.getPlacedAt());
    }

    // Rebuild the Order through its own doors (Builder, addItem, goTo), so every Order check still runs.
    public static Order fromJson(OrderJson d) {
        Order.Builder b = Order.forCustomer(d.customer());
        if (d.deliveryAddress() != null) {
            b.deliveryAddress(d.deliveryAddress());
        }
        if (d.phone() != null) {
            b.phone(d.phone());
        }
        if (d.note() != null) {
            b.note(d.note());
        }
        Order order = b.build();
        for (LineJson ln : d.lines()) {
            order.addItem(new SavedItem(ln.code(), ln.name(), ln.unitPrice(), ln.discountable()), ln.quantity());
        }
        order.goTo(d.status());
        if (d.placedAt() != null) {
            order.recordPlacedAt(d.placedAt());
        }
        return order;
    }

    public JsonMapper mapper() {
        return mapper;
    }
}
