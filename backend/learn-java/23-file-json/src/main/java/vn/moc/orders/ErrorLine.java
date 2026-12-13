package vn.moc.orders;

// A line skipped when importing the order file: the line number, the original content and the reason, so the cashier can fix it.
public record ErrorLine(int lineCount, String content, String reason) {
}
