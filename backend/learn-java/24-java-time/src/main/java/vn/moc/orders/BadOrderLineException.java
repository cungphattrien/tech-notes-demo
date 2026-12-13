package vn.moc.orders;

// A line in the end-of-shift order file that cannot be read as an order.
// A checked exception (extends Exception, not RuntimeException): whoever calls readLine(...) is FORCED by the compiler
// to handle it, because the file is hand-typed and a bad line is certain to happen, it is not a programming error.
public class BadOrderLineException extends Exception {

    private final int lineCount;
    private final String content;

    public BadOrderLineException(int lineCount, String content, String reason) {
        this(lineCount, content, reason, null);
    }

    // cause: the original exception (NumberFormatException, IllegalArgumentException...). Keep it so the stack trace has
    // a "Caused by" part and whoever fixes the error sees the real mistake, not only our own message.
    public BadOrderLineException(int lineCount, String content, String reason, Throwable cause) {
        super("Line " + lineCount + ": " + reason, cause);
        this.lineCount = lineCount;
        this.content = content;
    }

    public int getLineCount() {
        return lineCount;
    }

    public String getContent() {
        return content;
    }
}
