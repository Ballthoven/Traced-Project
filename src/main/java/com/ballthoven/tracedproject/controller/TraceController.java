package com.ballthoven.tracedproject.controller;

import com.ballthoven.tracedproject.model.*;
import com.ballthoven.tracedproject.storage.TraceStorage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class TraceController {

    private final TraceStorage storage;

    public TraceController(TraceStorage storage) {
        this.storage = storage;
    }

    @GetMapping("/health")
    public StatusResponse health() {
        return new StatusResponse();
    }

    @PostMapping("/spans")
    public ResponseEntity<StatusResponse> ingest(@RequestBody IngestRequest request) {
        if (request.getSpans() == null || request.getSpans().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        storage.ingest(request.getSpans());
        return ResponseEntity.accepted().body(new StatusResponse());
    }

    @GetMapping("/traces")
    public TraceListResponse listTraces(
            @RequestParam(required = false) Long after,
            @RequestParam(required = false) Long before,
            @RequestParam(defaultValue = "20") int limit) {

        if (limit < 1 || limit > 1000) limit = 20;
        List<TraceSummary> traces = storage.listTraces(after, before, limit);
        long total = storage.countTraces(after, before);
        return new TraceListResponse(traces, total);
    }

    @GetMapping("/traces/{traceId}")
    public ResponseEntity<TraceDetailsResponse> getTrace(@PathVariable String traceId) {
        Optional<List<Span>> spans = storage.getTrace(traceId);
        if (spans.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new TraceDetailsResponse(traceId, spans.get()));
    }
}