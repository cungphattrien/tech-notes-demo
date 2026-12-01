package vn.moc.donhang.thunghiem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Pha 8 ly, mỗi ly mất 500 ms (giả lập bằng sleep: thời gian chờ máy, không tốn CPU).
// Ba cách: một luồng làm lần lượt, một nhóm 4 luồng, và virtual thread (Java 21+).
public class ThuPhaChe {

    static String pha(int ly) throws InterruptedException {
        Thread.sleep(500);
        return "ly " + ly + " (" + tenLuong() + ")";
    }

    static String tenLuong() {
        Thread t = Thread.currentThread();
        return t.isVirtual() ? "virtual " + t.threadId() : t.getName();
    }

    public static void main(String[] args) throws Exception {
        List<Callable<String>> viec = new ArrayList<>();
        for (int ly = 1; ly <= 8; ly++) {
            int so = ly;
            viec.add(() -> pha(so));
        }

        long bd = System.nanoTime();
        for (Callable<String> v : viec) {
            v.call();
        }
        System.out.println("lần lượt:           " + (System.nanoTime() - bd) / 1_000_000 + " ms");

        // try-with-resources: từ Java 19, ExecutorService là AutoCloseable; close() chờ mọi việc xong rồi tắt.
        try (ExecutorService nhom = Executors.newFixedThreadPool(4)) {
            bd = System.nanoTime();
            List<Future<String>> ketQua = nhom.invokeAll(viec);       // giao hết, chờ hết
            System.out.println("nhóm 4 luồng:       " + (System.nanoTime() - bd) / 1_000_000 + " ms, "
                    + ketQua.get(0).get() + ", " + ketQua.get(4).get());
        }

        try (ExecutorService ao = Executors.newVirtualThreadPerTaskExecutor()) {
            bd = System.nanoTime();
            List<Future<String>> ketQua = ao.invokeAll(viec);
            System.out.println("virtual thread:     " + (System.nanoTime() - bd) / 1_000_000 + " ms, "
                    + ketQua.get(0).get() + ", " + ketQua.get(7).get());
        }

        // Quên tắt một nhóm luồng tự tạo: luồng của nó không phải daemon, chương trình không kết thúc được.
        ExecutorService quenTat = Executors.newFixedThreadPool(2);
        quenTat.submit(() -> pha(9));
        System.out.println("main xong, nhưng nhóm luồng quenTat vẫn sống...");
    }
}
