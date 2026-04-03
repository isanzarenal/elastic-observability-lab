package com.isanz.observabilitylab.controller;

import java.time.Instant;

import com.isanz.observabilitylab.model.ApiResponse;
import com.isanz.observabilitylab.service.PositionService;
import com.isanz.observabilitylab.service.TraceContextService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class PositionController {

    private final PositionService positionService;
    private final TraceContextService traceContextService;

    @GetMapping("/position")
    public ResponseEntity<ApiResponse> position(HttpServletRequest request) {
        String message = positionService.generatePosition(
                request,
                traceContextService.getTraceId(request),
                traceContextService.getRequestId(request)
        );
        return ResponseEntity.ok(new ApiResponse(
                Instant.now(),
                request.getRequestURI(),
                200,
                message,
                traceContextService.getRequestId(request),
                traceContextService.getTraceId(request)
        ));
    }
}
