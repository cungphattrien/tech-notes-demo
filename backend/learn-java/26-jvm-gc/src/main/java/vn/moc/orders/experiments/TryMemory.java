package vn.moc.orders.experiments;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

// How much memory the JVM is running with, and which garbage collector.
public class TryMemory {

    public static void main(String[] args) {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("Java version:         " + System.getProperty("java.version"));
        System.out.println("CPU cores:            " + runtime.availableProcessors());
        System.out.println("max heap (-Xmx):      " + runtime.maxMemory() / 1024 / 1024 + " MB");
        System.out.println("heap held:            " + runtime.totalMemory() / 1024 / 1024 + " MB");
        System.out.println("heap in use:          " + (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024 + " MB");
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println("garbage collector:    " + gc.getName());
        }
    }
}
