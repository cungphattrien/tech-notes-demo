# Part 1 (chapter 5): the same order flow as a monolith and as three services

One order does three things: create the order, reserve one unit of stock, charge the payment.
This folder builds that flow twice and measures what changes.

- **Shape A, monolith:** one Java process, one PostgreSQL database (`shop`). The three steps run inside ONE database transaction.
- **Shape B, three services:** `OrderService`, `InventoryService`, `PaymentService`. Each has its own database (`order_db`, `inventory_db`, `payment_db`) and they call each other over HTTP. There is no distributed transaction and no compensation: that is the point of the experiment.

Plain JDK (`com.sun.net.httpserver`, `java.net.http`) plus the PostgreSQL JDBC driver. No Spring in this part on purpose, so the numbers show the shape and not a framework.

## Run (only Docker is needed)

```bash
./run-demo.sh
```

It builds one image, runs shape A, measures it, tears it down, then does the same for shape B.
`Bench` is the same client for both shapes: 2000 good orders one at a time (latency), then 100 orders whose payment is declined (consistency). `docker stats` shows memory afterwards.

## What the numbers mean (and do not)

- One machine, Docker Desktop, loopback networking. A real network between services is slower than this, so the latency gap here is a lower bound for the network part.
- The gap mixes two things: two extra HTTP hops and two extra database commits (shape B commits in three databases). The demo does not separate them.
- Memory is `docker stats` after the run, with `-Xmx128m` on every JVM. It is a rough comparison, not a benchmark.
- Prices, AWS and Kubernetes are not involved.

`sample-output.txt` holds the output of two runs.
