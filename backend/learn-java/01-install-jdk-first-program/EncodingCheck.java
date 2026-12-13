import java.nio.charset.Charset;

public class EncodingCheck {
    public static void main(String[] args) {
        System.out.println("file.encoding   = " + System.getProperty("file.encoding"));
        System.out.println("native.encoding = " + System.getProperty("native.encoding"));
        System.out.println("stdout.encoding = " + System.getProperty("stdout.encoding"));
        System.out.println("System.out uses = " + System.out.charset());
        System.out.println("Default         = " + Charset.defaultCharset());
    }
}
