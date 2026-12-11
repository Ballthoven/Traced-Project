package com.ballthoven.tracedproject.storage;

import com.ballthoven.tracedproject.model.Span;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConcurrencyTests {

    @Test
    void concurrentIngestDoesNotCorruptState() throws InterruptedException {
        InMemoryTraceStorage storage = new InMemoryTraceStorage(30);
        int threads = 20;
        int spansPerThread = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        long now = System.currentTimeMillis() * 1_000_000L;

        for (int t = 0; t < threads; t++) {
            final int threadId = t;
            executor.submit(() -> {
                try {
                    List<Span> batch = new ArrayList<>();
                    for (int i = 0; i < spansPerThread; i++) {
                        int remainder = i % 5;
                        String traceId = "trace-" + threadId + "-" + remainder;

                        Span s = new Span();
                        s.setTraceId(traceId);
                        s.setSpanId("span-" + threadId + "-" + i);
                        s.setService("svc");
                        s.setOperation("op");
                        s.setStartTime(now + i);
                        s.setEndTime(now + i + 10_000_000);
                        s.setStatus("ok");
                        s.setTags(Map.of());

                        // First span of each remainder (i < 5) is the root for that trace
                        if (i < 5) {
                            s.setParentSpanId(null);
                        } else {
                            // Point at the root span of the same remainder
                            s.setParentSpanId("span-" + threadId + "-" + remainder);
                        }
                        batch.add(s);
                    }
                    storage.ingest(batch);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // 20 threads × 5 traces = 100 roots
        assertEquals(100, storage.countTraces(null, null));
    }
}