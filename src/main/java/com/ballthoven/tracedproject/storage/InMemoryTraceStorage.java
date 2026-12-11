package com.ballthoven.tracedproject.storage;

import com.ballthoven.tracedproject.model.Span;
import com.ballthoven.tracedproject.model.TraceSummary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Component
public class InMemoryTraceStorage implements TraceStorage {

    private final long windowNanos;
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Span>> traces = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Span> roots = new ConcurrentHashMap<>();

    public InMemoryTraceStorage(@Value("${WINDOW_MINUTES:30}") int windowMinutes) {
        this.windowNanos = windowMinutes * 60L * 1_000_000_000L;
    }

    @Override
    public void ingest(List<Span> spans) {
        long now = System.currentTimeMillis() * 1_000_000L;
        long cutoff = now - windowNanos;

        for (Span span : spans) {
            if (span.getStartTime() < cutoff) continue;
            traces.computeIfAbsent(span.getTraceId(), k -> new CopyOnWriteArrayList<>()).add(span);
            if (span.isRoot()) {
                roots.put(span.getTraceId(), span);
            }
        }
    }

    @Override
    public List<TraceSummary> listTraces(Long after, Long before, int limit) {
        return roots.entrySet().stream()
                .filter(e -> isInWindow(e.getValue().getStartTime()))
                .filter(e -> after == null || e.getValue().getStartTime() >= after)
                .filter(e -> before == null || e.getValue().getStartTime() < before)
                .sorted((a, b) -> Long.compare(b.getValue().getStartTime(), a.getValue().getStartTime()))
                .limit(limit)
                .map(e -> toSummary(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    @Override
    public long countTraces(Long after, Long before) {
        return roots.entrySet().stream()
                .filter(e -> isInWindow(e.getValue().getStartTime()))
                .filter(e -> after == null || e.getValue().getStartTime() >= after)
                .filter(e -> before == null || e.getValue().getStartTime() < before)
                .count();
    }

    @Override
    public Optional<List<Span>> getTrace(String traceId) {
        CopyOnWriteArrayList<Span> spans = traces.get(traceId);
        if (spans == null || spans.isEmpty()) return Optional.empty();

        Span root = roots.get(traceId);
        if (root == null || !isInWindow(root.getStartTime())) return Optional.empty();

        List<Span> sorted = new ArrayList<>(spans);
        sorted.sort(Comparator.comparingLong(Span::getStartTime));
        return Optional.of(sorted);
    }

    @Override
    @Scheduled(fixedRate = 10_000)
    public void evict() {
        long now = System.currentTimeMillis() * 1_000_000L;
        long cutoff = now - windowNanos;

        roots.entrySet().removeIf(e -> e.getValue().getStartTime() < cutoff);
        traces.entrySet().removeIf(e -> {
            CopyOnWriteArrayList<Span> spans = e.getValue();
            return spans.isEmpty() || spans.stream().allMatch(s -> s.getStartTime() < cutoff);
        });
    }

    private boolean isInWindow(long startTime) {
        long now = System.currentTimeMillis() * 1_000_000L;
        return startTime >= (now - windowNanos);
    }

    private TraceSummary toSummary(String traceId, Span root) {
        List<Span> spans = traces.getOrDefault(traceId, new CopyOnWriteArrayList<>());
        boolean hasError = spans.stream().anyMatch(Span::isError);
        long durationMs = (root.getEndTime() - root.getStartTime()) / 1_000_000L;
        return new TraceSummary(
                traceId,
                root.getService(),
                root.getOperation(),
                spans.size(),
                durationMs,
                root.getStartTime(),
                hasError ? "error" : "ok"
        );
    }
}