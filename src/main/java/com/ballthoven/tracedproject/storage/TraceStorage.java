package com.ballthoven.tracedproject.storage;

import com.ballthoven.tracedproject.model.Span;
import com.ballthoven.tracedproject.model.TraceSummary;
import java.util.List;
import java.util.Optional;

public interface TraceStorage {
    void ingest(List<Span> spans);
    List<TraceSummary> listTraces(Long after, Long before, int limit);
    long countTraces(Long after, Long before);
    Optional<List<Span>> getTrace(String traceId);
    void evict();
}