// Deliberately does not compile: catching the parent class (Exception) before the child class (NumberFormatException).
public class CatchOrder {
    public static void main(String[] args) {
        try {
            Integer.parseInt("two");
        } catch (Exception e) {
            System.out.println("general error");
        } catch (NumberFormatException e) {          // the child class comes after the parent class: it can never be reached
            System.out.println("bad number");
        }
    }
}
