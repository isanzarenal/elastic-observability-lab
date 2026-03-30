package com.isanz.observabilitylab.logging;

import java.io.IOException;

import com.isanz.observabilitylab.model.ElasticLogEvent;
import com.isanz.observabilitylab.service.ElasticLogService;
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
    private final ElasticLogEventFactory elasticLogEventFactory;
    private final ElasticLogService elasticLogService;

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
        ElasticLogEvent event = elasticLogEventFactory.create(request, statusCode, durationMs);
        String payload = toJson(event);

        elasticLogService.index(event);

        if (statusCode >= 500) {
            log.error(payload);
            return;
        }
        log.info(payload);
    }

    private String toJson(ElasticLogEvent payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (IOException ex) {
            log.warn("Failed to serialize request log payload", ex);
            return payload.toString();
        }
    }
}
