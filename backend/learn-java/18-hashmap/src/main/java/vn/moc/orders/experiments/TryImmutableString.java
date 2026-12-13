package vn.moc.orders.experiments;

// String is immutable: every method that "changes" a string returns a NEW string, and the old one stays as it was.
public class TryImmutableString {

    public static void main(String[] args) {
        String name = "  lan ";
        name.strip();                 // the result is thrown away
        name.toUpperCase();           // the result is thrown away
        System.out.println("After calling without assigning: [" + name + "]");

        String edited = name.strip();
        System.out.println("Assign the result to a new variable: [" + edited + "], the old variable is still [" + name + "]");

        String a = "Lan";
        String b = "Lan";
        String c = new String("Lan");
        String d = "  Lan ".strip();
        System.out.println("a == b: " + (a == b) + ", a == c: " + (a == c) + ", a == d: " + (a == d));
        System.out.println("a.equals(c): " + a.equals(c) + ", a.equals(d): " + a.equals(d));
    }
}
