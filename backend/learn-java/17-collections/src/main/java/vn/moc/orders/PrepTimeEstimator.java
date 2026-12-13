package vn.moc.orders;

import java.util.List;

// Estimate the waiting time at the bar: items are prepared one after another, so add up the minutes of each item.
// Only accepts things that are NeedsPreparation: the compiler does not let you pass a voucher here.
public class PrepTimeEstimator {

    public static int waitMinutes(List<? extends NeedsPreparation> item) {
        int total = 0;
        for (NeedsPreparation m : item) {
            total += m.prepMinutes();
        }
        return total;
    }
}
