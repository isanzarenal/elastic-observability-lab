package com.isanz.observabilitylab.model;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ElasticLogEvent(
        @JsonProperty("@timestamp") Instant timestamp,
        Service service,
        String environment,
        Log log,
        String message,
        Http http,
        Url url,
        @JsonProperty("duration_ms") long durationMs,
        Request request,
        String outcome
) {

    public record Service(String name) {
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
}
