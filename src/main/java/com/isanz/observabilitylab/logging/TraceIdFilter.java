package com.isanz.observabilitylab.logging;

import java.io.IOException;
import java.util.UUID;

import com.isanz.observabilitylab.config.ObservabilityProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
@RequiredArgsConstructor
public class TraceIdFilter extends OncePerRequestFilter {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_ATTRIBUTE = "traceId";

    private final ObservabilityProperties observabilityProperties;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String traceId = resolveTraceId(request);
        request.setAttribute(TRACE_ID_ATTRIBUTE, traceId);
        response.setHeader(getTraceHeaderName(), traceId);
        filterChain.doFilter(request, response);
    }

    private String resolveTraceId(HttpServletRequest request) {
        String headerValue = request.getHeader(getTraceHeaderName());
        if (StringUtils.hasText(headerValue)) {
            return headerValue;
        }
        return UUID.randomUUID().toString();
    }

    private String getTraceHeaderName() {
        return StringUtils.hasText(observabilityProperties.traceHeaderName())
                ? observabilityProperties.traceHeaderName()
                : TRACE_ID_HEADER;
    }
}
