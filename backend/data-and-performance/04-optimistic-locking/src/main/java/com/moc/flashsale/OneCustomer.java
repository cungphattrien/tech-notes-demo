package com.moc.flashsale;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Lets exactly one customer buy through each way, to see which SQL statements Hibernate sends. Only runs with the profile "sql". */
@Component
@Profile("sql")
class OneCustomer implements ApplicationRunner {

    private final SaleService saleService;
    private final JdbcClient jdbc;

    OneCustomer(SaleService saleService, JdbcClient jdbc) {
        this.saleService = saleService;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.sql("TRUNCATE sale_orders").update();
        jdbc.sql("UPDATE stock SET quantity = 10, version = 0").update();

        System.out.println("--- Way 1: no lock");
        saleService.sellWithoutLock("Lan");
        System.out.println("--- Way 2: pessimistic lock");
        saleService.sellWithPessimisticLock("Lan");
        System.out.println("--- Way 3: optimistic lock");
        saleService.sellWithOptimisticLock("Lan");
        System.out.println("--- Way 4: conditional UPDATE");
        saleService.sellWithAtomicUpdate("Lan");
    }
}
