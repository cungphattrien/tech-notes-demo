package vn.moc.donhang.thunghiem;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

// JVM đang chạy với bao nhiêu bộ nhớ, bộ dọn rác (garbage collector) nào.
public class ThuBoNho {

    public static void main(String[] args) {
        Runtime rt = Runtime.getRuntime();
        System.out.println("phiên bản Java:      " + System.getProperty("java.version"));
        System.out.println("số nhân CPU:         " + rt.availableProcessors());
        System.out.println("heap tối đa (-Xmx):  " + rt.maxMemory() / 1024 / 1024 + " MB");
        System.out.println("heap đang giữ:       " + rt.totalMemory() / 1024 / 1024 + " MB");
        System.out.println("heap đang dùng:      " + (rt.totalMemory() - rt.freeMemory()) / 1024 / 1024 + " MB");
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println("bộ dọn rác:          " + gc.getName());
        }
    }
}
