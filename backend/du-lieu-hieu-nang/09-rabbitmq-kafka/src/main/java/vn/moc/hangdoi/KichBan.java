package vn.moc.hangdoi;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Chạy lần lượt thí nghiệm RabbitMQ rồi Kafka. */
@Component
class KichBan implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String rabbit = System.getenv().getOrDefault("RABBIT_HOST", "localhost");
        String kafka = System.getenv().getOrDefault("KAFKA_BOOTSTRAP", "localhost:9094");
        new RabbitThiNghiem(rabbit).chay();
        new KafkaThiNghiem(kafka).chay();
    }
}
