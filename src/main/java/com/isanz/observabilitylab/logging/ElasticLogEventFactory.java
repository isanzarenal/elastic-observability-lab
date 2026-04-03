package com.isanz.observabilitylab.logging;

import java.time.Instant;

import com.isanz.observabilitylab.config.ObservabilityProperties;
import com.isanz.observabilitylab.model.ElasticLogEvent;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class ElasticLogEventFactory {

    private final ObservabilityProperties observabilityProperties;

    public ElasticLogEventFactory(ObservabilityProperties observabilityProperties) {
        this.observabilityProperties = observabilityProperties;
    }

    public ElasticLogEvent create(HttpServletRequest request, int statusCode, long durationMs) {
        return new ElasticLogEvent(
                Instant.now(),
                new ElasticLogEvent.Trace(getTraceId(request)),
                new ElasticLogEvent.Service(observabilityProperties.serviceName()),
                new ElasticLogEvent.Event("event", "application", "request.completed"),
                observabilityProperties.environment(),
                new ElasticLogEvent.Log(statusCode >= 500 ? "ERROR" : "INFO"),
                "HTTP request processed",
                new ElasticLogEvent.Http(
                        new ElasticLogEvent.HttpRequest(request.getMethod()),
                        new ElasticLogEvent.HttpResponse(statusCode)
                ),
                new ElasticLogEvent.Url(request.getRequestURI()),
                durationMs,
                new ElasticLogEvent.Request(getRequestId(request)),
                null,
                statusCode >= 400 ? "FAILURE" : "SUCCESS"
        );
    }

    private String getRequestId(HttpServletRequest request) {
        Object requestId = request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE);
        return requestId instanceof String value ? value : null;
    }

    private String getTraceId(HttpServletRequest request) {
        Object traceId = request.getAttribute(TraceIdFilter.TRACE_ID_ATTRIBUTE);
        return traceId instanceof String value ? value : null;
    }
}
