package vn.moc.orders.experiments;

// Three items, one with the wrong kind typed. The compiler cannot know that "do-uong da" is wrong.
public class TryItemsByKind {

    public static void main(String[] args) {
        ItemsByKind[] item = {
                new ItemsByKind("Bánh mì que", 15_000, "pastry", false),
                new ItemsByKind("Trà đào", 45_000, "iced-drink", true),
                new ItemsByKind("Cà phê sữa", 35_000, "iced drink", false), // typo: missing hyphen
        };
        for (ItemsByKind m : item) {
            System.out.println(m.description() + " -> " + m.unitPrice());
        }
    }
}
