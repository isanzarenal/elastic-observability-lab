package com.isanz.observabilitylab.logging;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import com.isanz.observabilitylab.config.ObservabilityProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
public class RequestLoggingFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final ObservabilityProperties observabilityProperties;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long startTime = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            logRequest(request, response, System.currentTimeMillis() - startTime);
        }
    }

    private void logRequest(HttpServletRequest request, HttpServletResponse response, long durationMs) {
        int statusCode = response.getStatus();
        String payload = toJson(buildLogPayload(request, statusCode, durationMs));

        if (statusCode >= 500) {
            log.error(payload);
            return;
        }
        log.info(payload);
    }

    private Map<String, Object> buildLogPayload(HttpServletRequest request, int statusCode, long durationMs) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("@timestamp", Instant.now());
        payload.put("service.name", observabilityProperties.serviceName());
        payload.put("environment", observabilityProperties.environment());
        payload.put("log.level", statusCode >= 500 ? "ERROR" : "INFO");
        payload.put("message", "HTTP request processed");
        payload.put("http.request.method", request.getMethod());
        payload.put("url.path", request.getRequestURI());
        payload.put("http.response.status_code", statusCode);
        payload.put("duration_ms", durationMs);
        payload.put("request.id", request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE));
        payload.put("outcome", statusCode >= 400 ? "FAILURE" : "SUCCESS");
        return payload;
    }

    private String toJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to serialize request log payload", ex);
            return payload.toString();
        }
    }
}
