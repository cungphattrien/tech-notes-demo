package com.moc.lag;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;

import org.apache.kafka.clients.consumer.CommitFailedException;
import org.apache.kafka.common.errors.RebalanceInProgressException;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/** One consumer of a group in its own thread. It "processes" every message by sleeping, and commits after every batch. */
final class Worker {

    private final String name;
    private final KafkaConsumer<String, String> consumer;
    private final long processMillis;
    private final Consumer<ConsumerRecord<String, String>> onRecord;
    private final Thread thread;
    private volatile boolean running = true;

    final AtomicLong processed = new AtomicLong();
    /** What the group coordinator took away from this consumer and gave to it, in order, with System.nanoTime(). */
    final List<String> events = new CopyOnWriteArrayList<>();
    final List<Long> eventTimes = new CopyOnWriteArrayList<>();
    volatile long firstRecordAt = -1;
    final java.util.concurrent.atomic.AtomicInteger commitFailures = new java.util.concurrent.atomic.AtomicInteger();
    /** System.nanoTime() of every processed message, to find the pauses afterwards. */
    final ConcurrentLinkedQueue<Long> processedAt = new ConcurrentLinkedQueue<>();

    Worker(String name, String group, String topic, String assignor, long processMillis, Consumer<ConsumerRecord<String, String>> onRecord) {
        this.name = name;
        this.processMillis = processMillis;
        this.onRecord = onRecord;
        this.consumer = Kafka.consumer(group, assignor);
        this.consumer.subscribe(List.of(topic), new ConsumerRebalanceListener() {
            @Override public void onPartitionsRevoked(Collection<TopicPartition> partitions) { event("revoked " + numbers(partitions)); }
            @Override public void onPartitionsAssigned(Collection<TopicPartition> partitions) { event("assigned " + numbers(partitions)); }
        });
        this.thread = new Thread(this::loop, name);
    }

    Worker start() {
        thread.start();
        return this;
    }

    private void loop() {
        try {
            while (running) {
                ConsumerRecords<String, String> batch = consumer.poll(Duration.ofMillis(100));
                for (ConsumerRecord<String, String> record : batch) {
                    if (processMillis > 0) sleep(processMillis);
                    if (onRecord != null) onRecord.accept(record);
                    if (firstRecordAt < 0) firstRecordAt = System.nanoTime();
                    processedAt.add(System.nanoTime());
                    processed.incrementAndGet();
                }
                if (!batch.isEmpty()) {
                    try {
                        consumer.commitSync();
                    } catch (RebalanceInProgressException | CommitFailedException e) {
                        // A rebalance ran while this batch was processed. The commit is skipped, so another consumer that now owns these
                        // partitions reads the uncommitted messages again (at-least-once: duplicates are possible).
                        commitFailures.incrementAndGet();
                    }
                }
            }
        } finally {
            consumer.close();
        }
    }

    void stop() throws InterruptedException {
        running = false;
        thread.join();
    }

    String name() { return name; }

    private void event(String text) {
        events.add(text);
        eventTimes.add(System.nanoTime());
    }

    private static List<Integer> numbers(Collection<TopicPartition> partitions) {
        return partitions.stream().map(TopicPartition::partition).sorted().toList();
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
