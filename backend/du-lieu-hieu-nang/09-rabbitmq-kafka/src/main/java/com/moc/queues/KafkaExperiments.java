package com.moc.queues;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** The Kafka experiments: key and partition, two consumer groups reading one topic, reading again from the start, and two consumers sharing the partitions. */
class KafkaExperiments {

    private final String bootstrap;
    private final String topic = "orders-" + System.currentTimeMillis();

    KafkaExperiments(String bootstrap) {
        this.bootstrap = bootstrap;
    }

    void run() throws Exception {
        try (AdminClient admin = AdminClient.create(Map.of("bootstrap.servers", bootstrap))) {
            admin.createTopics(List.of(new NewTopic(topic, 3, (short) 1))).all().get();
        }
        sendAndReadByGroup();
        twoConsumersShareThePartitions();
    }

    private Properties consumerConfig(String group) {
        Properties p = new Properties();
        p.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        p.put(ConsumerConfig.GROUP_ID_CONFIG, group);
        p.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        p.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        p.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");   // a new group reads from the first message still in the log
        p.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");     // we call commitSync ourselves once the messages are processed
        return p;
    }

    private void sendAndReadByGroup() throws Exception {
        System.out.println("=== Kafka 1. Send 9 messages to a topic with 3 partitions; the key decides the partition ===");
        Properties pp = new Properties();
        pp.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        pp.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        pp.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        String[] customers = {"customer-A", "customer-B", "customer-C"};
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(pp)) {
            for (int i = 1; i <= 9; i++) {
                String key = customers[(i - 1) % 3];
                RecordMetadata m = producer.send(new ProducerRecord<>(topic, key, "order " + i + " of " + key)).get();
                System.out.printf("message %d, key %s -> partition %d, offset %d%n", i, key, m.partition(), m.offset());
            }
        }
        System.out.println();

        System.out.println("=== Kafka 2. Two consumer groups read one topic, then read again ===");
        System.out.println("group email, first read: " + read("email", false) + " messages");
        System.out.println("group report, first read (another group, independent): " + read("report", false) + " messages");
        System.out.println("group email, second read (offset committed): " + read("email", false) + " messages");
        System.out.println("group email, read again from the start (seekToBeginning): " + read("email", true) + " messages");
        try (KafkaConsumer<String, String> c = new KafkaConsumer<>(consumerConfig("check"))) {
            Set<TopicPartition> partitions = new TreeSet<>(java.util.Comparator.comparingInt(TopicPartition::partition));
            c.partitionsFor(topic).forEach(i -> partitions.add(new TopicPartition(topic, i.partition())));
            Map<TopicPartition, Long> first = c.beginningOffsets(partitions);
            Map<TopicPartition, Long> last = c.endOffsets(partitions);
            long total = 0;
            for (TopicPartition tp : partitions) total += last.get(tp) - first.get(tp);
            System.out.println("messages still in the topic's log after all the reads: " + total);
        }
        System.out.println();
    }

    /** Reads the whole topic with one consumer of the given group, commits the offset, and returns the number of messages received. */
    private int read(String group, boolean fromStart) {
        int count = 0;
        try (KafkaConsumer<String, String> c = new KafkaConsumer<>(consumerConfig(group))) {
            c.subscribe(List.of(topic));
            if (fromStart) {
                c.poll(Duration.ofSeconds(2));       // so the consumer gets its partitions assigned
                c.seekToBeginning(c.assignment());
            }
            long deadline = System.currentTimeMillis() + 6000;
            int emptyPolls = 0;
            while (System.currentTimeMillis() < deadline && emptyPolls < 3) {
                ConsumerRecords<String, String> rs = c.poll(Duration.ofSeconds(1));
                if (rs.isEmpty()) emptyPolls++;
                else { emptyPolls = 0; count += rs.count(); }
            }
            c.commitSync();
        }
        return count;
    }

    /**
     * Two consumers of the same group: Kafka shares the partitions between them, each partition is read by only one consumer of the group.
     * Wait until both have their partitions before sending, so that neither consumer reads everything before the other joins the group.
     */
    private void twoConsumersShareThePartitions() throws Exception {
        System.out.println("=== Kafka 3. Two consumers of one group share the 3 partitions (send 12 more messages with 6 different keys) ===");
        Map<String, Set<Integer>> assigned = new ConcurrentHashMap<>();
        Map<String, AtomicInteger> received = new ConcurrentHashMap<>();
        AtomicBoolean stop = new AtomicBoolean(false);
        List<Thread> threads = new ArrayList<>();
        for (String name : new String[] {"consumer-1", "consumer-2"}) {
            received.put(name, new AtomicInteger());
            assigned.put(name, ConcurrentHashMap.newKeySet());
            Thread t = new Thread(() -> {
                try (KafkaConsumer<String, String> c = new KafkaConsumer<>(consumerConfig("payment"))) {
                    c.subscribe(List.of(topic));
                    while (!stop.get()) {
                        ConsumerRecords<String, String> rs = c.poll(Duration.ofMillis(300));
                        Set<Integer> ps = new TreeSet<>();
                        for (TopicPartition tp : c.assignment()) ps.add(tp.partition());
                        assigned.get(name).retainAll(ps);
                        assigned.get(name).addAll(ps);
                        received.get(name).addAndGet(rs.count());
                    }
                }
            });
            t.start();
            threads.add(t);
        }
        // Wait until the three partitions are shared between the two consumers (each has at least one).
        long deadline = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < deadline && !(assigned.get("consumer-1").size() >= 1 && assigned.get("consumer-2").size() >= 1
                && assigned.get("consumer-1").size() + assigned.get("consumer-2").size() == 3)) Thread.sleep(300);
        for (String name : new String[] {"consumer-1", "consumer-2"}) {
            received.get(name).set(0);   // count only the messages sent from now on
        }

        Properties pp = new Properties();
        pp.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        pp.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        pp.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        String[] keys = {"customer-A", "customer-B", "customer-C", "customer-D", "customer-E", "customer-F"};
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(pp)) {
            for (int i = 0; i < 12; i++) producer.send(new ProducerRecord<>(topic, keys[i % 6], "extra order " + i));
            producer.flush();
        }
        deadline = System.currentTimeMillis() + 20000;
        while (System.currentTimeMillis() < deadline && received.values().stream().mapToInt(AtomicInteger::get).sum() < 12) Thread.sleep(300);
        stop.set(true);
        for (Thread t : threads) t.join();
        for (String name : new String[] {"consumer-1", "consumer-2"}) {
            System.out.println(name + " was assigned partitions " + new TreeSet<>(assigned.get(name)) + ", read " + received.get(name) + " messages");
        }
    }
}
