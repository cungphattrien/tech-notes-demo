# Part 15 (stage 3): Kafka consumer lag, rebalance and the partition key

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). Apache Kafka 4.3.1 (one node, KRaft), the plain `kafka-clients` library, Spring Boot 4.1.2 and Java 25 only to run the scenario. The orders of the Moc shop are illustrative; the numbers come from one run on one machine (Docker Desktop on Windows).

Three experiments (`LagScenario.java`), with `Worker.java` (one consumer in a thread that "processes" a message by sleeping) and `Kafka.java` (helpers, including the lag calculation):

1. Lag: 400 orders per second arrive for 10 seconds, one consumer does 200 per second, so the lag grows; then two more consumers join the group and the lag drains.
2. A rebalance: what a consumer loses when another one joins, with the default assignors and with `CooperativeStickyAssignor`.
3. The partition key: 60% of the orders come from one customer; the share of the biggest partition and the order of that customer's messages with two kinds of keys.

## Run

```bash
bash run.sh                 # all three experiments, about 2 minutes (the first run downloads the Maven libraries)
EXPERIMENTS=2 bash run.sh   # only one of them
```

Only Docker is needed. `sample-output.txt` is the output of one run.

## Limits

One broker, three partitions, no crashed consumer (only consumers that join), no `max.poll.interval.ms` or `session.timeout.ms` experiment, no Spring Kafka. The producer has idempotence turned off, because with it on the broker of this lab answered some sends with `OutOfOrderSequenceException` and the run stalled (I did not find the reason); `max.in.flight.requests.per.connection=1` keeps the order of a partition without it. The first second of experiment 1 shows a burst of produced messages because the producer starts catching up after it connects.
