package com.isanz.observabilitylab.controller;

import java.time.Instant;

import com.isanz.observabilitylab.logging.RequestIdFilter;
import com.isanz.observabilitylab.logging.TraceIdFilter;
import com.isanz.observabilitylab.model.ApiResponse;
import com.isanz.observabilitylab.service.DemoService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoController {

    private final DemoService demoService;

    @GetMapping("/ok")
    public ResponseEntity<ApiResponse> ok(HttpServletRequest request) {
        return ResponseEntity.ok(buildResponse(request, 200, demoService.okMessage()));
    }

    @GetMapping("/slow")
    public ResponseEntity<ApiResponse> slow(HttpServletRequest request) {
        return ResponseEntity.ok(buildResponse(request, 200, demoService.slowMessage()));
    }

    @GetMapping("/error")
    public ResponseEntity<ApiResponse> error() {
        demoService.errorMessage();
        throw new IllegalStateException("Unreachable code");
    }

    @GetMapping("/random")
    public ResponseEntity<ApiResponse> random(HttpServletRequest request) {
        return ResponseEntity.ok(buildResponse(request, 200, demoService.randomMessage()));
    }

    private ApiResponse buildResponse(HttpServletRequest request, int status, String message) {
        return new ApiResponse(
                Instant.now(),
                request.getRequestURI(),
                status,
                message,
                getRequestId(request),
                getTraceId(request)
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
