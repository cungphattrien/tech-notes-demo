package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.core.JacksonException;

// Save the order book to JSON and read it back. @TempDir: JUnit creates a separate temp folder for each test and deletes it afterwards.
class OrderStoreTest {

    Menu menu = Menu.ofMocShop();
    OrderStore save = new OrderStore();

    @TempDir
    Path dir;

    @Test
    void writeThenReadKeepsOrder() throws IOException {
        Order hung = Order.forCustomer("Hùng")
                .deliveryAddress("12 Lý Thường Kiệt, Quận 10")
                .phone("090 123 4567")
                .note("Ít đá; gọi trước khi tới")
                .build();
        hung.addItem(menu.pick("tra-dao", Option.ICE), 2);
        hung.addItem(menu.pick("banh-mi-que"), 1);
        hung.moveTo(OrderStatus.PAID);
        Path file = dir.resolve("order-book.json");

        save.write(List.of(hung), file);
        Order readBack = save.doc(file).get(0);

        assertEquals("Hùng", readBack.getCustomerName());
        assertEquals(OrderStatus.PAID, readBack.getStatus());
        assertEquals("Ít đá; gọi trước khi tới", readBack.getNote());
        assertEquals("0901234567", readBack.getPhone());
        assertEquals(hung.payable(), readBack.payable());          // 99,900: the same item line, the same discount
        assertEquals("Trà đào (đá)", readBack.getLines().get(0).getItemName());
    }

    @Test
    void orderReadBackKeepsPriceAtOrderTimeWithoutAskingMenu() throws IOException {
        // At order time peach tea was 40,000 (the menu is 45,000 now).
        Files.writeString(dir.resolve("old.json"), """
                [{"customer":"Lan","status":"DONE",
                  "lines":[{"code":"MON-3","name":"Trà đào","quantity":2,"unitPrice":40000,"discountable":true}]}]""");

        Order lan = save.doc(dir.resolve("old.json")).get(0);

        assertEquals(80_000, lan.totalAmount());
        assertEquals(OrderStatus.DONE, lan.getStatus());
    }

    @Test
    void writeToMissingFolderAndLeaveNoTempFile() throws IOException {
        Path file = dir.resolve("2026").resolve("12").resolve("order-book.json");
        Order lan = new Order("Lan");
        lan.addItem(menu.pick("bac-xiu"), 1);

        save.write(List.of(lan), file);
        save.write(List.of(lan, lan), file);                        // the second write overwrites the first

        assertEquals(2, save.doc(file).size());
        try (Stream<Path> files = Files.list(file.getParent())) {
            assertEquals(List.of(file.getFileName()), files.map(Path::getFileName).toList());
        }
    }

    @Test
    void wrongStatusThrowsJacksonExceptionWhichIsUnchecked() throws IOException {
        Files.writeString(dir.resolve("bad.json"), "[{\"customer\":\"Lan\",\"status\":\"PAI\",\"lines\":[]}]");

        JacksonException e = assertThrows(JacksonException.class, () -> save.doc(dir.resolve("bad.json")));

        assertTrue(e.getOriginalMessage().contains("not one of the values accepted"));
        assertTrue(e instanceof RuntimeException);                // Jackson 3: no throws declaration needed
    }

    @Test
    void unknownFieldAndMissingItemListDoNotBreakTheFile() throws IOException {
        Files.writeString(dir.resolve("unknown.json"), "[{\"customer\":\"Lan\",\"status\":\"NEW\",\"kitchen\":\"ít ngọt\"}]");

        Order lan = save.doc(dir.resolve("unknown.json")).get(0);

        assertEquals("Lan", lan.getCustomerName());
        assertTrue(lan.getLines().isEmpty());
    }
}
