package com.moc.flashsale;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** The same stock table, but with @Version: on every UPDATE Hibernate adds "AND version = ?" and raises version by 1. */
@Entity
@Table(name = "stock")
public class Stock {
    @Id
    private String item;
    private int quantity;
    @Version
    private long version;

    public String getItem() { return item; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public long getVersion() { return version; }
}
