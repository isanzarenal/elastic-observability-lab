package com.isanz.observabilitylab.model;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ElasticLogEvent(
        @JsonProperty("@timestamp") Instant timestamp,
        Trace trace,
        Service service,
        Event event,
        String environment,
        Log log,
        String message,
        Http http,
        Url url,
        @JsonProperty("duration_ms") long durationMs,
        Request request,
        Health health,
        String outcome
) {

    public record Trace(String id) {
    }

    public record Service(String name) {
    }

    public record Event(String kind, String category, String action) {
    }

    public record Log(String level) {
    }

    public record Http(HttpRequest request, HttpResponse response) {
    }

    public record HttpRequest(String method) {
    }

    public record HttpResponse(@JsonProperty("status_code") int statusCode) {
    }

    public record Url(String path) {
    }

    public record Request(String id) {
    }

    public record Health(String status) {
    }
}
