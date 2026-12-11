# Part 9 (stage 3): RabbitMQ and Kafka, when to use which

A lab you can run to see where two queue systems differ, using the plain Java clients (`amqp-client`, `kafka-clients`).

- RabbitMQ 4.4.1: a work queue (a message is deleted after the ack), a message that was not acked is delivered again when the consumer dies, a fanout exchange gives every queue its own copy.
- Kafka 4.3.1 (KRaft, one node): the key decides the partition, two consumer groups read independently, reading again from the start, two consumers of one group share the partitions.

## Run

```
docker compose --profile scenario run --rm scenario
docker compose down -v
```

The first run takes a few minutes because Maven downloads the libraries. The output of one run is in `sample-output.txt`.

## Limits

No throughput measurement, only one broker of each kind, no cluster, no RabbitMQ Streams and no Spring AMQP/Spring Kafka.
Kafka experiment 3 is only stable because the code waits until both consumers have their partitions before sending the messages; without that, the consumer that joins first can read everything.
