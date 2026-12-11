package com.moc.cache;

import java.io.Serializable;
import java.util.List;

/** The report result: the top 3 best-selling items in a month. Needs Serializable because the Redis cache stores values with Java serialization by default. */
record TopItems(String month, List<SoldItem> items) implements Serializable {

    record SoldItem(String name, long cups) implements Serializable {}
}
