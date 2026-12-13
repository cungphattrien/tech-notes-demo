package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CounterTest {

    @Test
    void countsCharsAndMissingKeyIsZero() {
        Counter<String> count = new Counter<>();
        count.add("Trà đào", 2);
        count.add("Cà phê sữa");
        count.add("Trà đào");

        assertEquals(3, count.countOf("Trà đào"));
        assertEquals(0, count.countOf("Bạc xỉu"));
        assertEquals(List.of("Trà đào", "Cà phê sữa"), List.copyOf(count.all().keySet()));
    }

    @Test
    void sameClassCountsKeyIsSet() {
        Counter<Set<String>> count = new Counter<>();
        count.add(Set.of("Trà đào", "Bánh mì que"));
        count.add(Set.of("Bánh mì que", "Trà đào"));     // the same combo, a different order
        count.add(Set.of("Cà phê sữa"));

        assertEquals(2, count.countOf(Set.of("Trà đào", "Bánh mì que")));
        assertEquals(Map.entry(Set.of("Trà đào", "Bánh mì que"), 2), count.most(1).get(0));
    }

    @Test
    void tiesKeepOrderAndResultIsReadOnly() {
        Counter<String> count = new Counter<>();
        count.add("Bạc xỉu", 3);
        count.add("Trà đào", 3);
        count.add("Cà phê đen", 1);

        List<Map.Entry<String, Integer>> top = count.most(5);
        assertEquals(List.of("Bạc xỉu", "Trà đào", "Cà phê đen"), top.stream().map(Map.Entry::getKey).toList());
        assertThrows(UnsupportedOperationException.class, () -> count.all().put("Bánh mì que", 9));
    }
}
