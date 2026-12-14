package com.moc.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** An in-memory queue of orders to process (a stand-in for a real broker queue) with two metrics: its depth (a gauge) and the time an order waited (a timer). */
@Component
public class OrderQueue {

    private record Entry(long id, long enqueuedNanos) {}

    private final LinkedBlockingQueue<Entry> queue = new LinkedBlockingQueue<>();
    private final Timer waited;

    public OrderQueue(MeterRegistry registry) {
        // The gauge reads queue.size() every time the metric is collected. Micrometer keeps only a weak reference to `queue`; this field keeps it alive.
        Gauge.builder("moc.queue.depth", queue, LinkedBlockingQueue::size).description("Orders waiting").register(registry);
        this.waited = Timer.builder("moc.queue.wait").description("Time an order waited before it was taken").register(registry);
    }

    public void offer(long id) {
        queue.add(new Entry(id, System.nanoTime()));
    }

    /** Takes one order; returns false if the queue is empty. */
    public boolean processOne() {
        Entry e = queue.poll();
        if (e == null) return false;
        waited.record(System.nanoTime() - e.enqueuedNanos(), TimeUnit.NANOSECONDS);
        return true;
    }

    public int depth() {
        return queue.size();
    }
}
