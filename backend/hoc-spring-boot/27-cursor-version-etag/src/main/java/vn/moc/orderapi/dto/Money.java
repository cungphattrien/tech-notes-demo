package vn.moc.orderapi.dto;

// An amount with a unit: used in version 2.0 of the API, in place of the bare integer of version 1.0.
public record Money(long amount, String unit) {
}
