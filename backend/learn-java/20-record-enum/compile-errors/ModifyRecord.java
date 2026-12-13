import vn.moc.orders.BestSeller;

// Compile by hand to see the error: javac -cp ../target/classes -d ../target/errors ModifyRecord.java
public class ModifyRecord {

    public static void main(String[] args) {
        BestSeller item = new BestSeller("Trà đào", 3);
        item.quantity = 4;
    }
}
