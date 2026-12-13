// Deliberately does not compile: multi-catch combines two classes that are parent and child.
public class MultiCatchParentChild {
    public static void main(String[] args) {
        try {
            Integer.parseInt("two");
        } catch (NumberFormatException | IllegalArgumentException e) {   // NumberFormatException is the subclass
            System.out.println("bad data");
        }
    }
}
