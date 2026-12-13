package vn.moc.orderapi;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// One item on the menu, matching one row of the menu_items table.
// price is in dong (an integer), exactly as in backend/DOMAIN.md.
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id do PostgreSQL sinh (BIGSERIAL)
    private Long id;

    private String name;

    private long price;

    private String description;             // column added by migration V2, may be null

    protected MenuItem() {
        // Hibernate needs a no-argument constructor to build an object from a row
    }

    public MenuItem(String name, long price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public void changeNameAndPrice(String name, long price) {
        this.name = name;
        this.price = price;
    }
}
