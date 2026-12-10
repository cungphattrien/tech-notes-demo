package vn.moc.hangdoi;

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

/** Các thí nghiệm với Kafka: khóa và phân vùng, hai nhóm consumer cùng đọc một topic, đọc lại từ đầu, và hai consumer chia nhau phân vùng. */
class KafkaThiNghiem {

    private final String bootstrap;
    private final String topic = "don-hang-" + System.currentTimeMillis();

    KafkaThiNghiem(String bootstrap) {
        this.bootstrap = bootstrap;
    }

    void chay() throws Exception {
        try (AdminClient admin = AdminClient.create(Map.of("bootstrap.servers", bootstrap))) {
            admin.createTopics(List.of(new NewTopic(topic, 3, (short) 1))).all().get();
        }
        guiVaDocTheoNhom();
        haiConsumerChiaPhanVung();
    }

    private Properties cauHinhConsumer(String nhom) {
        Properties p = new Properties();
        p.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        p.put(ConsumerConfig.GROUP_ID_CONFIG, nhom);
        p.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        p.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        p.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");   // nhóm mới đọc từ tin đầu tiên còn trong log
        p.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");     // tự gọi commitSync khi đã xử lý xong
        return p;
    }

    private void guiVaDocTheoNhom() throws Exception {
        System.out.println("=== Kafka 1. Gửi 9 tin vào topic có 3 phân vùng; khóa quyết định phân vùng ===");
        Properties pp = new Properties();
        pp.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        pp.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        pp.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        String[] khach = {"khach-A", "khach-B", "khach-C"};
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(pp)) {
            for (int i = 1; i <= 9; i++) {
                String khoa = khach[(i - 1) % 3];
                RecordMetadata m = producer.send(new ProducerRecord<>(topic, khoa, "đơn " + i + " của " + khoa)).get();
                System.out.printf("tin %d, khóa %s -> phân vùng %d, offset %d%n", i, khoa, m.partition(), m.offset());
            }
        }
        System.out.println();

        System.out.println("=== Kafka 2. Hai nhóm consumer cùng đọc một topic, rồi đọc lại ===");
        System.out.println("nhóm email đọc lần 1: " + doc("email", false) + " tin");
        System.out.println("nhóm bao-cao đọc lần 1 (nhóm khác, độc lập): " + doc("bao-cao", false) + " tin");
        System.out.println("nhóm email đọc lần 2 (đã commit offset): " + doc("email", false) + " tin");
        System.out.println("nhóm email đọc lại từ đầu (seekToBeginning): " + doc("email", true) + " tin");
        try (KafkaConsumer<String, String> c = new KafkaConsumer<>(cauHinhConsumer("kiem-tra"))) {
            Set<TopicPartition> pv = new TreeSet<>(java.util.Comparator.comparingInt(TopicPartition::partition));
            c.partitionsFor(topic).forEach(i -> pv.add(new TopicPartition(topic, i.partition())));
            Map<TopicPartition, Long> dau = c.beginningOffsets(pv);
            Map<TopicPartition, Long> cuoi = c.endOffsets(pv);
            long tong = 0;
            for (TopicPartition tp : pv) tong += cuoi.get(tp) - dau.get(tp);
            System.out.println("số tin vẫn nằm trong log của topic sau tất cả các lần đọc: " + tong);
        }
        System.out.println();
    }

    /** Đọc hết topic bằng một consumer thuộc nhóm đã cho, commit offset, trả về số tin nhận được. */
    private int doc(String nhom, boolean tuDau) {
        int dem = 0;
        try (KafkaConsumer<String, String> c = new KafkaConsumer<>(cauHinhConsumer(nhom))) {
            c.subscribe(List.of(topic));
            if (tuDau) {
                c.poll(Duration.ofSeconds(2));       // để consumer được gán phân vùng
                c.seekToBeginning(c.assignment());
            }
            long han = System.currentTimeMillis() + 6000;
            int lanTrong = 0;
            while (System.currentTimeMillis() < han && lanTrong < 3) {
                ConsumerRecords<String, String> rs = c.poll(Duration.ofSeconds(1));
                if (rs.isEmpty()) lanTrong++;
                else { lanTrong = 0; dem += rs.count(); }
            }
            c.commitSync();
        }
        return dem;
    }

    /**
     * Hai consumer cùng nhóm: Kafka chia các phân vùng cho họ, mỗi phân vùng chỉ một consumer trong nhóm đọc.
     * Chờ cho cả hai được gán phân vùng xong rồi mới gửi tin, để không consumer nào đọc hết trước khi consumer kia vào nhóm.
     */
    private void haiConsumerChiaPhanVung() throws Exception {
        System.out.println("=== Kafka 3. Hai consumer cùng nhóm chia nhau 3 phân vùng (gửi thêm 12 tin với 6 khóa khác nhau) ===");
        Map<String, Set<Integer>> duocGan = new ConcurrentHashMap<>();
        Map<String, AtomicInteger> soTin = new ConcurrentHashMap<>();
        AtomicBoolean dung = new AtomicBoolean(false);
        List<Thread> luong = new ArrayList<>();
        for (String ten : new String[] {"consumer-1", "consumer-2"}) {
            soTin.put(ten, new AtomicInteger());
            duocGan.put(ten, ConcurrentHashMap.newKeySet());
            Thread t = new Thread(() -> {
                try (KafkaConsumer<String, String> c = new KafkaConsumer<>(cauHinhConsumer("thanh-toan"))) {
                    c.subscribe(List.of(topic));
                    while (!dung.get()) {
                        ConsumerRecords<String, String> rs = c.poll(Duration.ofMillis(300));
                        Set<Integer> ds = new TreeSet<>();
                        for (TopicPartition tp : c.assignment()) ds.add(tp.partition());
                        duocGan.get(ten).retainAll(ds);
                        duocGan.get(ten).addAll(ds);
                        soTin.get(ten).addAndGet(rs.count());
                    }
                }
            });
            t.start();
            luong.add(t);
        }
        // Đợi tới khi ba phân vùng đã chia xong cho hai consumer (mỗi consumer có ít nhất một).
        long han = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < han && !(duocGan.get("consumer-1").size() >= 1 && duocGan.get("consumer-2").size() >= 1
                && duocGan.get("consumer-1").size() + duocGan.get("consumer-2").size() == 3)) Thread.sleep(300);
        for (String ten : new String[] {"consumer-1", "consumer-2"}) {
            soTin.get(ten).set(0);   // chỉ đếm các tin gửi từ bây giờ
        }

        Properties pp = new Properties();
        pp.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        pp.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        pp.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        String[] khoa = {"khach-A", "khach-B", "khach-C", "khach-D", "khach-E", "khach-F"};
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(pp)) {
            for (int i = 0; i < 12; i++) producer.send(new ProducerRecord<>(topic, khoa[i % 6], "đơn thêm " + i));
            producer.flush();
        }
        han = System.currentTimeMillis() + 20000;
        while (System.currentTimeMillis() < han && soTin.values().stream().mapToInt(AtomicInteger::get).sum() < 12) Thread.sleep(300);
        dung.set(true);
        for (Thread t : luong) t.join();
        for (String ten : new String[] {"consumer-1", "consumer-2"}) {
            System.out.println(ten + " được gán phân vùng " + new TreeSet<>(duocGan.get(ten)) + ", đọc " + soTin.get(ten) + " tin");
        }
    }
}
