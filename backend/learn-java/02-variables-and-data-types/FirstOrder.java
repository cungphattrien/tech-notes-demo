public class FirstOrder {
    public static void main(String[] args) {
        String customer = "Lan";                 // text
        String item = "Cà phê sữa";
        int quantity = 2;                      // integer
        long itemPrice = 35000;                  // price in dong
        boolean alreadyPaid = false;         // true/false

        long totalAmount = quantity * itemPrice;     // int times long gives long

        System.out.println("Customer: " + customer);
        System.out.println("Item: " + item + " x " + quantity);
        System.out.println("Total: " + totalAmount + " dong");
        System.out.println("Paid: " + alreadyPaid);

        var note = "less ice";                 // var: let Java infer the type (here it is String)
        System.out.println("Note: " + note);
    }
}
