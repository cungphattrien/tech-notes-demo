package com.moc.queues;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;
import com.rabbitmq.client.GetResponse;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Three RabbitMQ experiments: a work queue, a message that is not acknowledged (ack), and one event sent to several queues. */
class RabbitExperiments {

    private final ConnectionFactory factory = new ConnectionFactory();

    RabbitExperiments(String host) {
        factory.setHost(host);
    }

    void run() throws Exception {
        workQueue();
        unackedMessage();
        eventToManyQueues();
    }

    /** 10 "send email" jobs, two workers take jobs from one queue; once a message is acknowledged RabbitMQ deletes it. */
    private void workQueue() throws Exception {
        System.out.println("=== RabbitMQ 1. Work queue: 10 jobs, 2 workers, each job takes 100 ms ===");
        try (Connection c = factory.newConnection(); Channel ch = c.createChannel()) {
            ch.confirmSelect();   // wait for the broker to confirm it received the messages before counting
            ch.queueDeclare("email-jobs", true, false, false, null);
            ch.queuePurge("email-jobs");
            for (int i = 1; i <= 10; i++) {
                ch.basicPublish("", "email-jobs", null, ("email for order " + i).getBytes(StandardCharsets.UTF_8));
            }
            ch.waitForConfirmsOrDie(5000);
            System.out.println("sent 10 messages; in the queue: " + ch.messageCount("email-jobs"));

            Map<String, AtomicInteger> counts = new ConcurrentHashMap<>();
            CountDownLatch done = new CountDownLatch(10);
            for (String name : new String[] {"worker-1", "worker-2"}) {
                Channel workerChannel = c.createChannel();
                workerChannel.basicQos(1);   // each worker takes the next message only after it acknowledged the previous one
                DeliverCallback cb = (tag, delivery) -> {
                    try {
                        Thread.sleep(100);   // pretend that sending an email takes 100 ms
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    counts.computeIfAbsent(name, k -> new AtomicInteger()).incrementAndGet();
                    workerChannel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);   // acknowledge: RabbitMQ deletes the message from the queue
                    done.countDown();
                };
                workerChannel.basicConsume("email-jobs", false, cb, t -> {});
            }
            done.await(30, TimeUnit.SECONDS);
            System.out.println("worker-1 processed: " + counts.get("worker-1") + " jobs, worker-2 processed: " + counts.get("worker-2") + " jobs");
            Thread.sleep(300);
            System.out.println("in the queue after everything is processed: " + ch.messageCount("email-jobs"));
            GetResponse late = ch.basicGet("email-jobs", true);
            System.out.println("a consumer arriving late reads the queue: " + (late == null ? "nothing" : "a message"));
        }
        System.out.println();
    }

    /** A consumer receives a message but dies before acknowledging: the message returns to the queue and is marked "redelivered". */
    private void unackedMessage() throws Exception {
        System.out.println("=== RabbitMQ 2. A consumer receives a message, then dies before the ack ===");
        try (Connection c = factory.newConnection(); Channel ch = c.createChannel()) {
            ch.confirmSelect();
            ch.queueDeclare("payment-jobs", true, false, false, null);
            ch.queuePurge("payment-jobs");
            for (int i = 1; i <= 3; i++) {
                ch.basicPublish("", "payment-jobs", null, ("pay for order " + i).getBytes(StandardCharsets.UTF_8));
            }
            ch.waitForConfirmsOrDie(5000);
            System.out.println("sent 3 messages; ready in the queue: " + ch.messageCount("payment-jobs"));

            Connection dyingConnection = factory.newConnection();
            Channel dyingChannel = dyingConnection.createChannel();
            GetResponse received = dyingChannel.basicGet("payment-jobs", false);   // receive, do NOT ack
            System.out.println("consumer received: \"" + new String(received.getBody(), StandardCharsets.UTF_8) + "\", redelivered: " + received.getEnvelope().isRedeliver());
            System.out.println("ready in the queue while that message is not acked: " + ch.messageCount("payment-jobs"));
            dyingConnection.close();   // the consumer dies (loses its connection) without acking
            Thread.sleep(500);
            System.out.println("after the consumer lost its connection, ready in the queue: " + ch.messageCount("payment-jobs"));
            GetResponse again = ch.basicGet("payment-jobs", true);
            System.out.println("read again: \"" + new String(again.getBody(), StandardCharsets.UTF_8) + "\", redelivered: " + again.getEnvelope().isRedeliver());
        }
        System.out.println();
    }

    /** One "new order" event is sent to a fanout exchange: every queue bound to it receives its own copy. */
    private void eventToManyQueues() throws Exception {
        System.out.println("=== RabbitMQ 3. One event, two queues (fanout exchange) ===");
        try (Connection c = factory.newConnection(); Channel ch = c.createChannel()) {
            ch.confirmSelect();
            ch.exchangeDeclare("order-events", "fanout", true);
            for (String q : new String[] {"send-email", "deduct-stock"}) {
                ch.queueDeclare(q, true, false, false, null);
                ch.queuePurge(q);
                ch.queueBind(q, "order-events", "");
            }
            for (int i = 1; i <= 3; i++) {
                ch.basicPublish("order-events", "", null, ("new order " + i).getBytes(StandardCharsets.UTF_8));
            }
            ch.waitForConfirmsOrDie(5000);
            System.out.println("sent 3 events; send-email: " + ch.messageCount("send-email") + ", deduct-stock: " + ch.messageCount("deduct-stock"));
            for (int i = 0; i < 3; i++) ch.basicGet("send-email", true);   // send-email reads everything
            System.out.println("after send-email read everything; send-email: " + ch.messageCount("send-email") + ", deduct-stock: " + ch.messageCount("deduct-stock"));
        }
        System.out.println();
    }
}
