package com.ballthoven.tracedproject.storage;

import com.ballthoven.tracedproject.model.Span;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EvictionTests {

    @Test
    void oldSpansAreEvicted() throws InterruptedException {
        // 1-minute window for faster test
        InMemoryTraceStorage storage = new InMemoryTraceStorage(1);
        long now = System.currentTimeMillis() * 1_000_000L;

        String traceId = "550e8400-e29b-41d4-a716-446655440002";
        Span oldRoot = new Span();
        oldRoot.setTraceId(traceId);
        oldRoot.setSpanId("root");
        oldRoot.setService("checkout");
        oldRoot.setOperation("old");
        oldRoot.setStartTime(now - 2 * 60L * 1_000_000_000L); // 2 minutes ago
        oldRoot.setEndTime(now - 2 * 60L * 1_000_000_000L + 100_000_000);
        oldRoot.setStatus("ok");
        oldRoot.setTags(Map.of());

        storage.ingest(List.of(oldRoot));
        assertEquals(0, storage.listTraces(null, null, 10).size()); // already outside window on ingest

        // Fresh span
        Span fresh = new Span();
        fresh.setTraceId("550e8400-e29b-41d4-a716-446655440003");
        fresh.setSpanId("root2");
        fresh.setService("checkout");
        fresh.setOperation("new");
        fresh.setStartTime(now);
        fresh.setEndTime(now + 50_000_000);
        fresh.setStatus("ok");
        fresh.setTags(Map.of());

        storage.ingest(List.of(fresh));
        assertEquals(1, storage.listTraces(null, null, 10).size());

        storage.evict();
        assertEquals(1, storage.listTraces(null, null, 10).size()); // still fresh
    }
}