package vn.moc.orderapi.practice;

import java.util.HashSet;
import java.util.Set;
import lombok.Data;

// Why not put @Data on an entity: the equals/hashCode that Lombok generates use EVERY field, including id.
// Hibernate assigns the id on save, so the object's hashCode changes after saving. Runs standalone, no Spring.
public class TryLombokData {

    // Like MenuItem if it were written with @Data: getter, setter, equals, hashCode, toString for every field.
    @Data
    static class ItemData {
        private Long id;
        private String name;
        private long price;
    }

    public static void main(String[] args) {
        ItemData returnItem = new ItemData();
        returnItem.setName("Trà vải");
        returnItem.setPrice(42_000);

        Set<ItemData> justAddedItem = new HashSet<>();
        justAddedItem.add(returnItem);
        System.out.println("Before saving: id=" + returnItem.getId() + ", hashCode=" + returnItem.hashCode()
                + ", contains=" + justAddedItem.contains(returnItem));

        returnItem.setId(6L);   // what Hibernate does after the INSERT and receiving the id from PostgreSQL
        System.out.println("After saving : id=" + returnItem.getId() + ", hashCode=" + returnItem.hashCode()
                + ", contains=" + justAddedItem.contains(returnItem));
        System.out.println("The set still has " + justAddedItem.size() + " elements: " + justAddedItem);

        returnItem.setPrice(-5_000);   // @Data also generates a setter for every field: nobody stops a negative price any more
        System.out.println("After setPrice(-5000): " + returnItem);
    }
}
