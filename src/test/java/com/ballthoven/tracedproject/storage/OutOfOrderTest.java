package com.ballthoven.tracedproject.storage;

import com.ballthoven.tracedproject.model.Span;
import com.ballthoven.tracedproject.model.TraceSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OutOfOrderTest {

    private InMemoryTraceStorage storage;
    private long now;

    @BeforeEach
    void setUp() {
        storage = new InMemoryTraceStorage(30);
        now = System.currentTimeMillis() * 1_000_000L;
    }

    @Test
    void childrenArriveBeforeRoot_areLinkedCorrectly() {
        String traceId = "550e8400-e29b-41d4-a716-446655440000";

        //Child first
        Span child = span(traceId, "child-1", "root-1", "inventory", "reserve", now + 20_000_000, now + 100_000_000, "ok");
        storage.ingest(List.of(child));

        //Root later
        Span root = span(traceId, "root-1", null, "checkout", "place_order", now, now + 150_000_000, "ok");
        storage.ingest(List.of(root));

        List<TraceSummary> traces = storage.listTraces(null, null, 10);
        assertEquals(1, traces.size());
        assertEquals(2, traces.get(0).getSpanCount());
        assertEquals("ok", traces.get(0).getStatus());

        Optional<List<Span>> detail = storage.getTrace(traceId);
        assertTrue(detail.isPresent());
        assertEquals(2, detail.get().size());
    }

    @Test
    void errorInChildMakesTraceError() {
        String traceId = "550e8400-e29b-41d4-a716-446655440001";

        Span root = span(traceId, "root-1", null, "checkout", "place_order", now, now + 100_000_000, "ok");
        Span child = span(traceId, "child-1", "root-1", "payment", "charge", now + 10_000_000, now + 80_000_000, "error");

        storage.ingest(List.of(root, child));

        TraceSummary summary = storage.listTraces(null, null, 10).get(0);
        assertEquals("error", summary.getStatus());
        assertEquals(2, summary.getSpanCount());
    }

    private Span span(String traceId, String spanId, String parentId, String service, String op,
                      long start, long end, String status) {
        Span s = new Span();
        s.setTraceId(traceId);
        s.setSpanId(spanId);
        s.setParentSpanId(parentId);
        s.setService(service);
        s.setOperation(op);
        s.setStartTime(start);
        s.setEndTime(end);
        s.setStatus(status);
        s.setTags(Map.of());
        return s;
    }
}