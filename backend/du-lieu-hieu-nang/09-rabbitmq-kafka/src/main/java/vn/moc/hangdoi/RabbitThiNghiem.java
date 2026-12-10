package vn.moc.hangdoi;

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

/** Ba thí nghiệm với RabbitMQ: hàng đợi việc, tin chưa được xác nhận (ack), và một sự kiện gửi tới nhiều hàng đợi. */
class RabbitThiNghiem {

    private final ConnectionFactory factory = new ConnectionFactory();

    RabbitThiNghiem(String host) {
        factory.setHost(host);
    }

    void chay() throws Exception {
        hangDoiViec();
        tinChuaAck();
        suKienNhieuHangDoi();
    }

    /** 10 việc "gửi email", hai worker cùng lấy việc từ một hàng đợi; tin được xác nhận xong thì RabbitMQ xóa. */
    private void hangDoiViec() throws Exception {
        System.out.println("=== RabbitMQ 1. Hàng đợi việc: 10 việc, 2 worker, mỗi việc xử lý mất 100 ms ===");
        try (Connection c = factory.newConnection(); Channel ch = c.createChannel()) {
            ch.confirmSelect();   // đợi broker xác nhận đã nhận tin trước khi đếm
            ch.queueDeclare("viec-gui-email", true, false, false, null);
            ch.queuePurge("viec-gui-email");
            for (int i = 1; i <= 10; i++) {
                ch.basicPublish("", "viec-gui-email", null, ("email đơn " + i).getBytes(StandardCharsets.UTF_8));
            }
            ch.waitForConfirmsOrDie(5000);
            System.out.println("đã gửi 10 tin; trong hàng đợi: " + ch.messageCount("viec-gui-email"));

            Map<String, AtomicInteger> dem = new ConcurrentHashMap<>();
            CountDownLatch xong = new CountDownLatch(10);
            for (String ten : new String[] {"worker-1", "worker-2"}) {
                Channel kenh = c.createChannel();
                kenh.basicQos(1);   // mỗi worker chỉ nhận tin tiếp theo khi đã xác nhận tin trước
                DeliverCallback cb = (tag, giao) -> {
                    try {
                        Thread.sleep(100);   // giả vờ gửi email mất 100 ms
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    dem.computeIfAbsent(ten, k -> new AtomicInteger()).incrementAndGet();
                    kenh.basicAck(giao.getEnvelope().getDeliveryTag(), false);   // xác nhận: RabbitMQ xóa tin khỏi hàng đợi
                    xong.countDown();
                };
                kenh.basicConsume("viec-gui-email", false, cb, t -> {});
            }
            xong.await(30, TimeUnit.SECONDS);
            System.out.println("worker-1 xử lý: " + dem.get("worker-1") + " việc, worker-2 xử lý: " + dem.get("worker-2") + " việc");
            Thread.sleep(300);
            System.out.println("trong hàng đợi sau khi xử lý xong: " + ch.messageCount("viec-gui-email"));
            GetResponse muon = ch.basicGet("viec-gui-email", true);
            System.out.println("một consumer đến muộn đọc hàng đợi: " + (muon == null ? "không có gì" : "có tin"));
        }
        System.out.println();
    }

    /** Consumer nhận tin nhưng chết trước khi xác nhận: tin quay lại hàng đợi và được đánh dấu "đã giao lại". */
    private void tinChuaAck() throws Exception {
        System.out.println("=== RabbitMQ 2. Consumer nhận tin rồi chết trước khi ack ===");
        try (Connection c = factory.newConnection(); Channel ch = c.createChannel()) {
            ch.confirmSelect();
            ch.queueDeclare("viec-thanh-toan", true, false, false, null);
            ch.queuePurge("viec-thanh-toan");
            for (int i = 1; i <= 3; i++) {
                ch.basicPublish("", "viec-thanh-toan", null, ("thanh toán đơn " + i).getBytes(StandardCharsets.UTF_8));
            }
            ch.waitForConfirmsOrDie(5000);
            System.out.println("đã gửi 3 tin; sẵn sàng trong hàng đợi: " + ch.messageCount("viec-thanh-toan"));

            Connection ketNoiChet = factory.newConnection();
            Channel kenhChet = ketNoiChet.createChannel();
            GetResponse nhan = kenhChet.basicGet("viec-thanh-toan", false);   // nhận, KHÔNG ack
            System.out.println("consumer nhận: \"" + new String(nhan.getBody(), StandardCharsets.UTF_8) + "\", đã giao lại: " + nhan.getEnvelope().isRedeliver());
            System.out.println("sẵn sàng trong hàng đợi khi tin đó chưa được ack: " + ch.messageCount("viec-thanh-toan"));
            ketNoiChet.close();   // consumer chết (mất kết nối) mà chưa ack
            Thread.sleep(500);
            System.out.println("sau khi consumer mất kết nối, sẵn sàng trong hàng đợi: " + ch.messageCount("viec-thanh-toan"));
            GetResponse lai = ch.basicGet("viec-thanh-toan", true);
            System.out.println("đọc lại: \"" + new String(lai.getBody(), StandardCharsets.UTF_8) + "\", đã giao lại: " + lai.getEnvelope().isRedeliver());
        }
        System.out.println();
    }

    /** Một sự kiện "đơn mới" gửi tới exchange kiểu fanout: mỗi hàng đợi được nối vào nhận một bản sao riêng. */
    private void suKienNhieuHangDoi() throws Exception {
        System.out.println("=== RabbitMQ 3. Một sự kiện, hai hàng đợi (exchange fanout) ===");
        try (Connection c = factory.newConnection(); Channel ch = c.createChannel()) {
            ch.confirmSelect();
            ch.exchangeDeclare("su-kien-don", "fanout", true);
            for (String q : new String[] {"gui-email", "tru-kho"}) {
                ch.queueDeclare(q, true, false, false, null);
                ch.queuePurge(q);
                ch.queueBind(q, "su-kien-don", "");
            }
            for (int i = 1; i <= 3; i++) {
                ch.basicPublish("su-kien-don", "", null, ("đơn mới " + i).getBytes(StandardCharsets.UTF_8));
            }
            ch.waitForConfirmsOrDie(5000);
            System.out.println("đã gửi 3 sự kiện; gui-email: " + ch.messageCount("gui-email") + ", tru-kho: " + ch.messageCount("tru-kho"));
            for (int i = 0; i < 3; i++) ch.basicGet("gui-email", true);   // gui-email đọc hết
            System.out.println("sau khi gui-email đọc hết; gui-email: " + ch.messageCount("gui-email") + ", tru-kho: " + ch.messageCount("tru-kho"));
        }
        System.out.println();
    }
}
