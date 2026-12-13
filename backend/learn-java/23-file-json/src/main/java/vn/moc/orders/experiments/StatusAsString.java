package vn.moc.orders.experiments;

// The first version of the order status: a string. The rule "a done or cancelled order cannot be cancelled again"
// written with equals. The data comes from many places: the app, the cashier counter, a hand-typed file.
public class StatusAsString {

    static boolean cancellable(String status) {
        return !status.equals("DONE") && !status.equals("CANCELLED");
    }

    public static void main(String[] args) {
        String[] fromAllPlaces = {"NEW", "DONE", "done", "DONE ", "Done", "CANCELED"};
        for (String t : fromAllPlaces) {
            System.out.printf("[%s] can cancel? %b%n", t, cancellable(t));
        }
    }
}
