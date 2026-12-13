package vn.moc.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

// Import the end-of-shift order file: a bad line does not lose the good ones, errors carry line numbers, a missing file reports IOException.
class OrderImporterTest {

    OrderImporter importOrder = new OrderImporter(Menu.ofMocShop());

    ImportResult imported(String... line) throws IOException {
        return importOrder.imported(new BufferedReader(new StringReader(String.join("\n", line))));
    }

    @Test
    void validLinesBecomeOrdersWithRightStatus() throws IOException {
        ImportResult res = imported("Lan;tra-dao:2,banh-mi-que:1;PAID", "Hùng;ca-phe-sua:1;DONE");

        assertEquals(2, res.validOrder().size());
        assertEquals(OrderStatus.PAID, res.validOrder().get(0).getStatus());
        assertEquals(94_500, res.validOrder().get(0).payable());   // 105.000 - 10%
        assertEquals(OrderStatus.DONE, res.validOrder().get(1).getStatus());
        assertTrue(res.errorLine().isEmpty());
    }

    @Test
    void oneBadLineDoesNotLoseGoodLines() throws IOException {
        ImportResult res = imported("Lan;tra-dao:2;PAID", "Mai;bac-xiu:two;PAID", "Bảo;bac-xiu:1;NEW");

        assertEquals(2, res.validOrder().size());
        assertEquals(1, res.errorLine().size());
        ErrorLine error = res.errorLine().get(0);
        assertEquals(2, error.lineCount());
        assertEquals("Mai;bac-xiu:two;PAID", error.content());
    }

    @Test
    void lineNumberCountsCommentAndBlankLines() throws IOException {
        ImportResult res = imported("# file header", "", "Nam;tra-sua:1;NEW");

        assertEquals(3, res.errorLine().get(0).lineCount());
    }

    @Test
    void errorHasOriginalExceptionAsCause() {
        BadOrderLineException e = assertThrows(BadOrderLineException.class,
                () -> importOrder.readLine("Mai;bac-xiu:two;PAID", 4));

        assertEquals("Line 4: For input string: \"two\"", e.getMessage());
        assertInstanceOf(NumberFormatException.class, e.getCause());
    }

    @Test
    void everyKindOfBadDataBecomesErrorLine() throws IOException {
        ImportResult res = imported(
                "Nam;tra-sua:1;NEW",          // unknown item code
                "Phúc;ca-phe-den:0;PAID",     // quantity 0
                "Thảo;ca-phe-sua:2;PAI",      // mistyped status
                " ;bac-xiu:1;NEW",            // blank name
                "Vy;banh-mi-que:3");          // missing status

        assertEquals(0, res.validOrder().size());
        assertEquals(5, res.errorLine().size());
    }

    @Test
    void stripBomAtStartOfExcelFile() throws IOException {
        ImportResult res = imported("\uFEFFLan;tra-dao:2;PAID");

        assertEquals("Lan", res.validOrder().get(0).getCustomerName());
    }

    @Test
    void missingFileThrowsNoSuchFileException() {
        assertThrows(NoSuchFileException.class, () -> importOrder.importFile(Path.of("data/missing.txt")));
    }
}
