package vn.moc.orders;

import java.text.Normalizer;
import java.util.Locale;

// Normalise the string the user typed, before saving or comparing.
// Every method returns a NEW string: String is immutable, the string passed in is never changed.
public final class NameNormalizer {

    private NameNormalizer() {
    }

    // The name to store and print: Unicode in NFC form, spaces trimmed at both ends, several spaces in the middle collapsed into one.
    // Keep the upper and lower case the customer typed.
    public static String name(String name) {
        if (name == null) {
            return null;
        }
        String nfc = Normalizer.normalize(name, Normalizer.Form.NFC);
        return nfc.strip().replaceAll("\\s+", " ");
    }

    // A key to COMPARE names: like name(...) and then lowercase. "  lan ", "Lan" and "LAN" give the same key.
    // Locale.ROOT: the result does not depend on the language of the machine running the program.
    public static String compareKey(String name) {
        return name(name).toLowerCase(Locale.ROOT);
    }

    // Vietnamese phone number: remove spaces, dots, hyphens and parentheses; change a leading +84 or 84 to 0.
    // After that exactly 10 digits starting with 0 must remain, otherwise throw an error that includes the original string.
    public static String phone(String raw) {
        String digits = raw.replaceAll("[\\s.()-]", "");
        if (digits.startsWith("+84")) {
            digits = "0" + digits.substring(3);
        } else if (digits.startsWith("84") && digits.length() == 11) {
            digits = "0" + digits.substring(2);
        }
        if (!digits.matches("0\\d{9}")) {
            throw new IllegalArgumentException("Invalid phone number: " + raw);
        }
        return digits;
    }
}
