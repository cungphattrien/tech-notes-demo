package com.moc.queues;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Runs the RabbitMQ experiments, then the Kafka ones. */
@Component
class QueueScenario implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String rabbit = System.getenv().getOrDefault("RABBIT_HOST", "localhost");
        String kafka = System.getenv().getOrDefault("KAFKA_BOOTSTRAP", "localhost:9094");
        new RabbitExperiments(rabbit).run();
        new KafkaExperiments(kafka).run();
    }
}
