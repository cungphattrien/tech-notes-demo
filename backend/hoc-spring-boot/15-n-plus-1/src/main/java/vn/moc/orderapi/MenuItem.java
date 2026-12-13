package vn.moc.orderapi;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// One item on the menu, matching one row of the menu_items table.
// price is in dong (an integer), exactly as in backend/DOMAIN.md.
@Entity
@Table(name = "menu_items")
@Getter                                             // sinh getId(), getName(), getPrice(), getDescription()
@NoArgsConstructor(access = AccessLevel.PROTECTED)  // empty constructor for Hibernate, not open to the outside
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id do PostgreSQL sinh (BIGSERIAL)
    private Long id;

    private String name;

    private long price;

    private String description;             // column added by migration V2, may be null

    public MenuItem(String name, long price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    public void changeNameAndPrice(String name, long price) {
        this.name = name;
        this.price = price;
    }
}
