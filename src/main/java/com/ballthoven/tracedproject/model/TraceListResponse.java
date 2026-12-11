package com.ballthoven.tracedproject.model;

import java.util.List;

public class TraceListResponse {
    private List<TraceSummary> traces;
    private long total;

    public TraceListResponse(List<TraceSummary> traces, long total) {
        this.traces = traces;
        this.total = total;
    }

    public List<TraceSummary> getTraces() { return traces; }
    public long getTotal() { return total; }
}