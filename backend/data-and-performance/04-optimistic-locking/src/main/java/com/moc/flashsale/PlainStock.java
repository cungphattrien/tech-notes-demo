package com.moc.flashsale;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** The stock table seen without a version column: Hibernate cannot know about a conflict. */
@Entity
@Table(name = "stock")
public class PlainStock {
    @Id
    private String item;
    private int quantity;

    public String getItem() { return item; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
