package vn.moc.orders.experiments;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import vn.moc.orders.Order;
import vn.moc.orders.Menu;

// The first approach: give the Order straight to Jackson, then read it back as an Order.
public class TryJacksonWorks {

    public static void main(String[] args) {
        JsonMapper mapper = JsonMapper.builder().build();
        Menu menu = Menu.ofMocShop();

        Order order = new Order("Lan");
        order.addItem(menu.pick("tra-dao"), 2);

        String json = mapper.writeValueAsString(order);
        System.out.println("write: " + json);

        try {
            mapper.readValue(json, Order.class);
        } catch (JacksonException e) {
            System.out.println("read: " + e.getClass().getSimpleName() + ": " + e.getOriginalMessage());
        }
    }
}
