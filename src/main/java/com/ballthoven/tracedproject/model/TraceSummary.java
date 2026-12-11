package com.ballthoven.tracedproject.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TraceSummary {

    @JsonProperty("trace_id")
    private String traceId;

    @JsonProperty("root_service")
    private String rootService;

    @JsonProperty("root_operation")
    private String rootOperation;

    @JsonProperty("span_count")
    private int spanCount;

    @JsonProperty("duration_ms")
    private long durationMs;

    @JsonProperty("start_time")
    private long startTime;

    private String status;

    public TraceSummary() {}

    public TraceSummary(String traceId, String rootService, String rootOperation,
                        int spanCount, long durationMs, long startTime, String status) {
        this.traceId = traceId;
        this.rootService = rootService;
        this.rootOperation = rootOperation;
        this.spanCount = spanCount;
        this.durationMs = durationMs;
        this.startTime = startTime;
        this.status = status;
    }

    public String getTraceId() { return traceId; }
    public String getRootService() { return rootService; }
    public String getRootOperation() { return rootOperation; }
    public int getSpanCount() { return spanCount; }
    public long getDurationMs() { return durationMs; }
    public long getStartTime() { return startTime; }
    public String getStatus() { return status; }
}
