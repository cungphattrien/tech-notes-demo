package com.moc.lag;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.CooperativeStickyAssignor;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/** Three experiments: lag growing and draining, the pause of a rebalance, and a skewed partition key. */
@Component
class LagScenario implements ApplicationRunner {

    private static final int PARTITIONS = 3;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String only = System.getenv().getOrDefault("EXPERIMENTS", "1,2,3");   // for example EXPERIMENTS=2 runs only the second one
        if (only.contains("1")) experiment1Lag();
        if (only.contains("2")) experiment2Rebalance();
        if (only.contains("3")) experiment3Keys();
        System.exit(0);   // the Kafka client threads would keep the JVM alive for a while
    }

    // 1. Orders arrive at 400 per second, a consumer needs 5 ms per order (200 per second): the lag grows. Then two more consumers join.
    private void experiment1Lag() throws Exception {
        System.out.println("=== 1. Lag: 400 orders/s arrive for 10 s, one consumer does 200/s, then two more consumers join ===");
        String topic = "orders-lag-" + UUID.randomUUID().toString().substring(0, 8);
        String group = "billing";
        Kafka.createTopic(topic, PARTITIONS);
        List<Worker> workers = new ArrayList<>();
        workers.add(new Worker("consumer-1", group, topic, null, 5, null).start());
        AtomicLong produced = new AtomicLong();
        CountDownLatch started = new CountDownLatch(1);
        Thread producerThread = new Thread(() -> {
            try (KafkaProducer<String, String> producer = Kafka.producer()) {
                producer.partitionsFor(topic);   // connect and fetch the metadata before the clock starts
                started.countDown();
                long start = System.nanoTime();
                for (int i = 0; i < 4000; i++) {
                    long due = start + i * 2_500_000L;   // 400 per second
                    while (System.nanoTime() < due) Thread.onSpinWait();
                    producer.send(new ProducerRecord<>(topic, "customer-" + (i % 50), "order " + i));
                    produced.incrementAndGet();
                }
                producer.flush();
            }
        }, "producer");
        producerThread.start();
        started.await();
        long t0 = System.nanoTime();
        try (AdminClient admin = AdminClient.create(Map.of("bootstrap.servers", Kafka.BOOTSTRAP))) {
            boolean joined = false;
            for (int second = 1; second <= 40; second++) {
                Thread.sleep(1000L - ((System.nanoTime() - t0) / 1_000_000L) % 1000L);
                long lag = Kafka.lag(admin, group, topic, PARTITIONS);
                long done = workers.stream().mapToLong(w -> w.processed.get()).sum();
                System.out.printf("t=%2ds  produced %4d  processed %4d  lag %4d  consumers %d%n", second, produced.get(), done, lag, workers.size());
                if (second == 10 && !joined) {
                    workers.add(new Worker("consumer-2", group, topic, null, 5, null).start());
                    workers.add(new Worker("consumer-3", group, topic, null, 5, null).start());
                    joined = true;
                    System.out.println("        -> consumer-2 and consumer-3 joined the group");
                }
                if (second > 10 && lag == 0 && done >= produced.get()) break;
            }
        }
        for (Worker w : workers) w.stop();
        System.out.println("processed by each consumer: " + workers.stream().map(w -> w.name() + " " + w.processed.get()).toList());
    }

    private static void waitUntil(java.util.function.BooleanSupplier condition, long timeoutMs, String what) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > deadline) throw new IllegalStateException("timed out waiting for " + what);
            Thread.sleep(20);
        }
    }

    // 2. What a rebalance does when consumer-2 joins: with the default assignors, and with the cooperative one.
    private void experiment2Rebalance() throws Exception {
        System.out.println();
        System.out.println("=== 2. A rebalance: consumer-1 reads steadily (2 ms per message), then consumer-2 joins (3 partitions) ===");
        String[][] strategies = {{"default (range first)", null}, {"CooperativeStickyAssignor", CooperativeStickyAssignor.class.getName()}};
        for (String[] strategy : strategies) {
            String topic = "orders-rebalance-" + UUID.randomUUID().toString().substring(0, 8);
            Kafka.createTopic(topic, PARTITIONS);
            try (KafkaProducer<String, String> producer = Kafka.producer()) {
                for (int i = 0; i < 3000; i++) producer.send(new ProducerRecord<>(topic, "customer-" + (i % 50), "order " + i));
                producer.flush();
            }
            Worker first = new Worker("consumer-1", "rb-" + topic, topic, strategy[1], 2, null).start();
            waitUntil(() -> first.processed.get() >= 500, 30_000, "consumer-1 to read 500 messages");
            int eventsBefore = first.events.size();
            long joinAt = System.nanoTime();
            Worker second = new Worker("consumer-2", "rb-" + topic, topic, strategy[1], 2, null).start();
            waitUntil(() -> first.processed.get() + second.processed.get() >= 2500, 60_000, "2500 messages to be processed (consumer-1 " + first.processed.get() + ", consumer-2 " + second.processed.get() + ")");
            Thread.sleep(500);
            long longestGapMs = 0;
            long previous = -1;
            for (long at : first.processedAt) {
                if (previous >= 0 && at > joinAt) longestGapMs = Math.max(longestGapMs, (at - previous) / 1_000_000L);
                previous = at;
            }
            System.out.println(strategy[0] + ":");
            System.out.println("  consumer-1 after consumer-2 joined: " + first.events.subList(eventsBefore, first.events.size()));
            System.out.println("  consumer-2: " + second.events);
            System.out.println("  commits skipped because of the rebalance: consumer-1 " + first.commitFailures.get() + ", consumer-2 " + second.commitFailures.get());
            System.out.printf("  consumer-2 read its first message %d ms after it started; consumer-1 stopped for %d ms at most%n",
                    (second.firstRecordAt - joinAt) / 1_000_000L, longestGapMs);
            first.stop();
            second.stop();
        }
    }

    // 3. The partition key: a customer that sends most of the orders, and what happens to the order of messages.
    private void experiment3Keys() throws Exception {
        System.out.println();
        System.out.println("=== 3. The partition key: 6000 orders, 60% of them from customer-A, 9 other customers share the rest ===");
        for (String variant : new String[] {"key = customer", "key = customer + order number"}) {
            String topic = "orders-keys-" + UUID.randomUUID().toString().substring(0, 8);
            Kafka.createTopic(topic, PARTITIONS);
            Map<Integer, Integer> perPartition = new TreeMap<>();
            Random random = new Random(42);
            Map<String, Integer> sequence = new HashMap<>();
            try (KafkaProducer<String, String> producer = Kafka.producer()) {
                List<java.util.concurrent.Future<org.apache.kafka.clients.producer.RecordMetadata>> sends = new ArrayList<>();
                for (int i = 0; i < 6000; i++) {
                    String customer = random.nextDouble() < 0.6 ? "customer-A" : "customer-" + (char) ('B' + random.nextInt(9));
                    int seq = sequence.merge(customer, 1, Integer::sum);
                    String key = variant.equals("key = customer") ? customer : customer + "#" + i;
                    sends.add(producer.send(new ProducerRecord<>(topic, key, customer + ":" + seq)));
                }
                for (var f : sends) perPartition.merge(f.get().partition(), 1, Integer::sum);
            }
            // read everything with one consumer and count how often the orders of customer-A arrive out of order
            AtomicInteger outOfOrder = new AtomicInteger();
            Map<String, Integer> last = new HashMap<>();
            AtomicInteger count = new AtomicInteger();
            Worker reader = new Worker("reader", "keys-" + topic, topic, null, 0, r -> {
                String[] parts = r.value().split(":");
                int seq = Integer.parseInt(parts[1]);
                Integer before = last.put(parts[0], seq);
                if (parts[0].equals("customer-A") && before != null && seq < before) outOfOrder.incrementAndGet();
                count.incrementAndGet();
            }).start();
            waitUntil(() -> count.get() >= 6000, 60_000, "6000 messages to be read");
            reader.stop();
            int max = perPartition.values().stream().mapToInt(Integer::intValue).max().orElse(0);
            System.out.printf("%-32s messages per partition %s, biggest partition %.0f%%, customer-A read out of order %d times%n",
                    variant, perPartition, 100.0 * max / 6000, outOfOrder.get());
        }
    }
}
