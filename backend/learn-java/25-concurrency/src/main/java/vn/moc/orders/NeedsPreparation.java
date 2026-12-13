package vn.moc.orders;

// A small interface for exactly one need of the bar: how many minutes this item needs.
// Vouchers and combos do not need to implement it, so they do not have to write a meaningless method.
public interface NeedsPreparation {

    int prepMinutes();
}
