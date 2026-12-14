package com.moc.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Looks up a menu item. The "database" is a 2 ms sleep (a stand-in for a query, there is no database in this part),
 * and every real load is counted in moc.menu.loads, so the cache metrics can be checked against our own count.
 */
@Service
public class MenuService {

    private final Counter loads;

    public MenuService(MeterRegistry registry) {
        this.loads = Counter.builder("moc.menu.loads").description("Times the menu was really loaded (cache miss)").register(registry);
    }

    /** One entry per dish: 200 possible keys. */
    @Cacheable("menu-by-item")
    public String byItem(int itemId) {
        return load("item-" + itemId);
    }

    /** One entry per dish and per customer: 200 x many customers possible keys, the key is too specific. */
    @Cacheable(cacheNames = "menu-by-item-customer", key = "#itemId + ':' + #customerId")
    public String byItemAndCustomer(int itemId, int customerId) {
        return load("item-" + itemId + "-for-" + customerId);
    }

    private String load(String value) {
        loads.increment();
        try {
            Thread.sleep(2);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return value;
    }
}
