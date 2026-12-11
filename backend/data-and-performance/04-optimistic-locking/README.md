# Part 4 (stage 3): Optimistic and pessimistic locking, fixing the overselling of the last item

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). This is the first step of the `flash-sale` project (selling a limited quantity
while many people order at the same time), separate from `order-api`. Spring Boot 4.1.2, Java 25, PostgreSQL 17.
The data of the Moc shop is illustrative; the measurements are numbers from the machine that ran the demo (12 cores, Docker Desktop), a single machine.

It continues part 3 (`../03-transaction-mvcc/`): when two customers buy the last flan, the database oversells. This part moves that scenario into
Spring Data JPA and tries four ways of selling: no lock, a pessimistic lock (`PESSIMISTIC_WRITE`), an optimistic lock (`@Version` with retries), and a conditional
`UPDATE`. Every scenario lets 100 customers (100 threads) each buy 1 flan while the stock is 10 (or 100).

## Run

Only Docker is needed, no Java or Maven installation (Maven runs in a container, the downloaded libraries are kept in the `m2` volume).

```bash
docker compose up -d db                 # PostgreSQL 17 on port 5443
docker compose run --rm scenario        # 100 customers, two scenarios (10 flans and 100 flans), 3 rounds each (the first run takes a few minutes to download libraries)
docker compose run --rm scenario mvn -q spring-boot:run -Dspring-boot.run.profiles=sql   # one customer, prints the SQL of every way
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` before the `docker` commands. The source is in `src/main/java/com/moc/flashsale/`: `SaleService.java` has the four ways of selling,
`SaleScenario.java` runs the 100 threads, `OneCustomer.java` prints the SQL. Flyway creates the tables (`V1__stock_and_sale_orders.sql`).
`sample-output.txt` is the output of one run; the times and the number of retries differ between runs, and so does the oversold count of way 1.
Clean up: `docker compose down -v`.
