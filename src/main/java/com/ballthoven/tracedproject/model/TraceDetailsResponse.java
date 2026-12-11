package com.ballthoven.tracedproject.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class TraceDetailsResponse {
    @JsonProperty("trace_id")
    private String traceId;
    private List<Span> spans;

    public TraceDetailsResponse(String traceId, List<Span> spans) {
        this.traceId = traceId;
        this.spans = spans;
    }

    public String getTraceId() { return traceId; }
    public List<Span> getSpans() { return spans; }
}