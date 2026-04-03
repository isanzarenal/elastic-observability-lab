package com.isanz.observabilitylab.service;

import com.isanz.observabilitylab.logging.RequestIdFilter;
import com.isanz.observabilitylab.logging.TraceIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

@Service
public class TraceContextService {

    public String getRequestId(HttpServletRequest request) {
        Object requestId = request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE);
        return requestId instanceof String value ? value : null;
    }

    public String getTraceId(HttpServletRequest request) {
        Object traceId = request.getAttribute(TraceIdFilter.TRACE_ID_ATTRIBUTE);
        return traceId instanceof String value ? value : null;
    }
}
