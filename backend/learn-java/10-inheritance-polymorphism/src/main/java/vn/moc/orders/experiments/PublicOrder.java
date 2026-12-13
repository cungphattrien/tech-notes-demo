package vn.moc.orders.experiments;

import java.util.ArrayList;
import java.util.List;

// The first approach: a class only to hold data, with every field public. See TryPublicOrder.
public class PublicOrder {
    public String guestName;
    public List<String> itemName = new ArrayList<>();
    public List<Integer> quantity = new ArrayList<>();
    public List<Long> unitPrice = new ArrayList<>();

    public long totalAmount() {
        long total = 0;
        for (int i = 0; i < itemName.size(); i++) {
            total += quantity.get(i) * unitPrice.get(i);
        }
        return total;
    }
}
