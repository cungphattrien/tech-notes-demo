package vn.moc.donhang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BoDemTest {

    @Test
    void demChuoiVaKhoaChuaCoLaKhong() {
        BoDem<String> dem = new BoDem<>();
        dem.them("Trà đào", 2);
        dem.them("Cà phê sữa");
        dem.them("Trà đào");

        assertEquals(3, dem.cua("Trà đào"));
        assertEquals(0, dem.cua("Bạc xỉu"));
        assertEquals(List.of("Trà đào", "Cà phê sữa"), List.copyOf(dem.tatCa().keySet()));
    }

    @Test
    void cungMotClassDemDuocKhoaLaSet() {
        BoDem<Set<String>> dem = new BoDem<>();
        dem.them(Set.of("Trà đào", "Bánh mì que"));
        dem.them(Set.of("Bánh mì que", "Trà đào"));     // cùng combo, khác thứ tự
        dem.them(Set.of("Cà phê sữa"));

        assertEquals(2, dem.cua(Set.of("Trà đào", "Bánh mì que")));
        assertEquals(Map.entry(Set.of("Trà đào", "Bánh mì que"), 2), dem.nhieuNhat(1).get(0));
    }

    @Test
    void nhieuNhatBangNhauGiuThuTuVaKetQuaChiDoc() {
        BoDem<String> dem = new BoDem<>();
        dem.them("Bạc xỉu", 3);
        dem.them("Trà đào", 3);
        dem.them("Cà phê đen", 1);

        List<Map.Entry<String, Integer>> top = dem.nhieuNhat(5);
        assertEquals(List.of("Bạc xỉu", "Trà đào", "Cà phê đen"), top.stream().map(Map.Entry::getKey).toList());
        assertThrows(UnsupportedOperationException.class, () -> dem.tatCa().put("Bánh mì que", 9));
    }
}
