package com.moc.flashsale;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

interface PlainStockRepository extends JpaRepository<PlainStock, String> {

    /** Pessimistic lock: with PostgreSQL, Hibernate sends SELECT ... FOR NO KEY UPDATE, so whoever arrives later must wait until this transaction ends. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from PlainStock t where t.item = :item")
    Optional<PlainStock> lockForRead(@Param("item") String item);

    /** Atomic decrement: the in-stock condition is inside the UPDATE itself. Returns the number of rows changed (0 means sold out). */
    @Modifying
    @Query("update PlainStock t set t.quantity = t.quantity - 1 where t.item = :item and t.quantity > 0")
    int decrementIfAvailable(@Param("item") String item);
}

interface StockRepository extends JpaRepository<Stock, String> {}

interface SaleOrderRepository extends JpaRepository<SaleOrder, Long> {}
