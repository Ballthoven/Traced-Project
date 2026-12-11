package com.ballthoven.tracedproject.controller;

import com.ballthoven.tracedproject.model.IngestRequest;
import com.ballthoven.tracedproject.model.Span;
import com.ballthoven.tracedproject.model.TraceDetailsResponse;
import com.ballthoven.tracedproject.model.TraceListResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TraceControllerTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void healthReturnsOk() {
        ResponseEntity<String> response = restTemplate.getForEntity(url("/health"), String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("ok"));
    }

    @Test
    void ingestAndRetrieveTrace() {
        long now = System.currentTimeMillis() * 1_000_000L;
        String traceId = "550e8400-e29b-41d4-a716-446655440000";

        Span root = new Span();
        root.setTraceId(traceId);
        root.setSpanId("6ba7b810-9dad-11d1-80b4-00c04fd430c8");
        root.setService("checkout");
        root.setOperation("place_order");
        root.setStartTime(now);
        root.setEndTime(now + 150_000_000L);
        root.setStatus("ok");
        root.setTags(Map.of("user.id", "123"));

        Span child = new Span();
        child.setTraceId(traceId);
        child.setSpanId("6ba7b811-9dad-11d1-80b4-00c04fd430c8");
        child.setParentSpanId("6ba7b810-9dad-11d1-80b4-00c04fd430c8");
        child.setService("inventory");
        child.setOperation("reserve_stock");
        child.setStartTime(now + 20_000_000L);
        child.setEndTime(now + 100_000_000L);
        child.setStatus("error");
        child.setTags(Map.of());

        IngestRequest request = new IngestRequest();
        request.setSpans(List.of(root, child));
        ResponseEntity<String> postResponse = restTemplate.postForEntity(
                url("/spans"), request, String.class);
        assertEquals(HttpStatus.ACCEPTED, postResponse.getStatusCode());


        ResponseEntity<TraceListResponse> listResponse = restTemplate.getForEntity(
                url("/traces"), TraceListResponse.class);
        assertEquals(HttpStatus.OK, listResponse.getStatusCode());
        assertNotNull(listResponse.getBody());
        assertEquals(1, listResponse.getBody().getTotal());
        assertEquals(1, listResponse.getBody().getTraces().size());
        assertEquals("error", listResponse.getBody().getTraces().get(0).getStatus());
        assertEquals(2, listResponse.getBody().getTraces().get(0).getSpanCount());


        ResponseEntity<TraceDetailsResponse> detailResponse = restTemplate.getForEntity(
                url("/traces/" + traceId), TraceDetailsResponse.class);
        assertEquals(HttpStatus.OK, detailResponse.getStatusCode());
        assertNotNull(detailResponse.getBody());
        assertEquals(2, detailResponse.getBody().getSpans().size());
    }

    @Test
    void missingTraceReturns404() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                url("/traces/does-not-exist"), String.class);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}