package com.ballthoven.tracedproject.model;

import java.util.List;


public class IngestRequest {
    private List<Span> spans;

    public List<Span> getSpans() { return spans; }
    public void setSpans(List<Span> spans) { this.spans = spans; }
}