package com.moc.flashsale;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/** Four ways to sell the last flan. Each method handles one customer, and each attempt runs in its own transaction (the default READ COMMITTED level). */
@Service
public class SaleService {

    public static final String ITEM = "Flan";
    public static final int MAX_ATTEMPTS = 5;

    public enum Result { SUCCESS, SOLD_OUT, GAVE_UP }

    private final TransactionTemplate tx;
    private final PlainStockRepository plain;
    private final StockRepository versioned;
    private final SaleOrderRepository orders;

    /** How many times we had to retry because of a version conflict (only way 3 uses it). */
    public final AtomicInteger retryCount = new AtomicInteger();

    SaleService(TransactionTemplate tx, PlainStockRepository plain, StockRepository versioned, SaleOrderRepository orders) {
        this.tx = tx;
        this.plain = plain;
        this.versioned = versioned;
        this.orders = orders;
    }

    /** Way 1: no lock. Read, check, change the number in memory, then save: the typical JPA "load, modify, save". */
    public Result sellWithoutLock(String customer) {
        return tx.execute(status -> {
            PlainStock stock = plain.findById(ITEM).orElseThrow();
            if (stock.getQuantity() <= 0) return Result.SOLD_OUT;
            stock.setQuantity(stock.getQuantity() - 1);   // Hibernate writes UPDATE ... SET quantity = <new number> at commit
            orders.save(new SaleOrder(customer, ITEM, 1));
            return Result.SUCCESS;
        });
    }

    /** Way 2: pessimistic lock. The row is locked right when it is read, so whoever arrives later waits and then reads the new number. */
    public Result sellWithPessimisticLock(String customer) {
        return tx.execute(status -> {
            PlainStock stock = plain.lockForRead(ITEM).orElseThrow();
            if (stock.getQuantity() <= 0) return Result.SOLD_OUT;
            stock.setQuantity(stock.getQuantity() - 1);
            orders.save(new SaleOrder(customer, ITEM, 1));
            return Result.SUCCESS;
        });
    }

    /** Way 3: optimistic lock with @Version. Nothing is locked; if someone changed the row first, the commit fails and we try again from the start. */
    public Result sellWithOptimisticLock(String customer) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return tx.execute(status -> {
                    Stock stock = versioned.findById(ITEM).orElseThrow();
                    if (stock.getQuantity() <= 0) return Result.SOLD_OUT;
                    stock.setQuantity(stock.getQuantity() - 1);   // UPDATE ... WHERE item = ? AND version = ?
                    orders.save(new SaleOrder(customer, ITEM, 1));
                    return Result.SUCCESS;
                });
            } catch (OptimisticLockingFailureException e) {
                retryCount.incrementAndGet();
                randomPause();
            }
        }
        return Result.GAVE_UP;
    }

    /** Way 4: a conditional UPDATE. The database checks the stock and decrements in one step. */
    public Result sellWithAtomicUpdate(String customer) {
        return tx.execute(status -> {
            if (plain.decrementIfAvailable(ITEM) == 0) return Result.SOLD_OUT;
            orders.save(new SaleOrder(customer, ITEM, 1));
            return Result.SUCCESS;
        });
    }

    /** Pause 1 to 5 ms before retrying, so the threads do not keep colliding at exactly the same moment. */
    private static void randomPause() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(1, 6));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
