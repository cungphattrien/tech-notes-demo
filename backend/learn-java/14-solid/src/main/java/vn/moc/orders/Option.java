package vn.moc.orders;

// An option the customer adds to a drink: cup size, ice, hot, topping. Only data: a name and a surcharge.
public record Option(String name, long surcharge) {

    public static final Option LARGE_CUP = new Option("ly lớn", 10_000);
    public static final Option ICE = new Option("đá", 3_000);        // plastic cup
    public static final Option HOT = new Option("nóng", 0);
    public static final Option TAPIOCA = new Option("trân châu", 8_000);
    public static final Option PEACH_JELLY = new Option("thạch đào", 6_000);

    public Option {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Option name must not be blank");
        }
        if (surcharge < 0) {
            throw new IllegalArgumentException("Surcharge must not be negative: " + surcharge);
        }
    }
}
