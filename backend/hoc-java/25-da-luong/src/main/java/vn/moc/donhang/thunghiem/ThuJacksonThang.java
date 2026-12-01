package vn.moc.donhang.thunghiem;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import vn.moc.donhang.Order;
import vn.moc.donhang.ThucDon;

// Cách đầu tiên: đưa thẳng Order cho Jackson, rồi đọc lại thành Order.
public class ThuJacksonThang {

    public static void main(String[] args) {
        JsonMapper mapper = JsonMapper.builder().build();
        ThucDon thucDon = ThucDon.cuaQuanMoc();

        Order don = new Order("Lan");
        don.themMon(thucDon.goi("tra-dao"), 2);

        String json = mapper.writeValueAsString(don);
        System.out.println("ghi: " + json);

        try {
            mapper.readValue(json, Order.class);
        } catch (JacksonException e) {
            System.out.println("đọc: " + e.getClass().getSimpleName() + ": " + e.getOriginalMessage());
        }
    }
}
