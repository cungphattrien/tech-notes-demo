package vn.moc.donhang.thunghiem;

import java.util.List;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import vn.moc.donhang.DonJson;

// File JSON không đúng như mình nghĩ: thừa trường, gõ sai trạng thái, thiếu danh sách món, sai cú pháp.
public class ThuJsonLa {

    public static void main(String[] args) {
        JsonMapper mapper = JsonMapper.builder().build();
        String[] tinhHuong = {
            "thừa trường bep",  "[{\"khach\":\"Lan\",\"trangThai\":\"PAID\",\"bep\":\"ít ngọt\",\"dong\":[]}]",
            "trạng thái PAI",   "[{\"khach\":\"Lan\",\"trangThai\":\"PAI\",\"dong\":[]}]",
            "thiếu dong",       "[{\"khach\":\"Lan\",\"trangThai\":\"NEW\"}]",
            "thiếu dấu phẩy",   "[{\"khach\":\"Lan\" \"trangThai\":\"NEW\"}]",
        };
        for (int i = 0; i < tinhHuong.length; i += 2) {
            try {
                List<DonJson> ds = mapper.readValue(tinhHuong[i + 1], new TypeReference<List<DonJson>>() { });
                System.out.println(tinhHuong[i] + " -> đọc được: " + ds);
            } catch (JacksonException e) {
                System.out.println(tinhHuong[i] + " -> " + e.getClass().getSimpleName() + ": " + e.getOriginalMessage()
                        + " (dòng " + e.getLocation().getLineNr() + ", cột " + e.getLocation().getColumnNr() + ")");
            }
        }
        System.out.println("JacksonException là RuntimeException? " + RuntimeException.class.isAssignableFrom(JacksonException.class));
    }
}
