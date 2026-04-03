package com.isanz.observabilitylab.logging;

import java.time.Instant;

import com.isanz.observabilitylab.config.ObservabilityProperties;
import com.isanz.observabilitylab.model.ElasticLogEvent;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class FlowEventFactory {

    private final ObservabilityProperties observabilityProperties;

    public FlowEventFactory(ObservabilityProperties observabilityProperties) {
        this.observabilityProperties = observabilityProperties;
    }

    public ElasticLogEvent createGatewayEvent(
            HttpServletRequest request,
            String traceId,
            String requestId,
            String action,
            String message,
            long durationMs,
            String outcome
    ) {
        return new ElasticLogEvent(
                Instant.now(),
                new ElasticLogEvent.Trace(traceId),
                new ElasticLogEvent.Service("gateway"),
                new ElasticLogEvent.Event("event", "application", action),
                observabilityProperties.environment(),
                new ElasticLogEvent.Log(logLevel(outcome)),
                message,
                new ElasticLogEvent.Http(
                        new ElasticLogEvent.HttpRequest(request.getMethod()),
                        null
                ),
                new ElasticLogEvent.Url(request.getRequestURI()),
                durationMs,
                new ElasticLogEvent.Request(requestId),
                null,
                outcome
        );
    }

    public ElasticLogEvent createServiceEvent(
            String traceId,
            String requestId,
            String serviceName,
            String action,
            String message,
            long durationMs,
            String outcome
    ) {
        return new ElasticLogEvent(
                Instant.now(),
                new ElasticLogEvent.Trace(traceId),
                new ElasticLogEvent.Service(serviceName),
                new ElasticLogEvent.Event("event", "application", action),
                observabilityProperties.environment(),
                new ElasticLogEvent.Log(logLevel(outcome)),
                message,
                null,
                null,
                durationMs,
                new ElasticLogEvent.Request(requestId),
                null,
                outcome
        );
    }

    public ElasticLogEvent createHealthEvent(String serviceName, String status, String message) {
        return new ElasticLogEvent(
                Instant.now(),
                null,
                new ElasticLogEvent.Service(serviceName),
                new ElasticLogEvent.Event("event", "health", "health.check"),
                observabilityProperties.environment(),
                new ElasticLogEvent.Log(logLevel(status)),
                message,
                null,
                null,
                0,
                null,
                new ElasticLogEvent.Health(status),
                status
        );
    }

    private String logLevel(String outcome) {
        return switch (outcome) {
            case "FAILURE", "DOWN" -> "ERROR";
            case "DEGRADED" -> "WARN";
            default -> "INFO";
        };
    }
}
