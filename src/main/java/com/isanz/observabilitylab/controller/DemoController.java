package com.isanz.observabilitylab.controller;

import java.time.Instant;
import java.util.UUID;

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
    public ResponseEntity<ApiResponse> error(HttpServletRequest request) {
        return ResponseEntity.internalServerError()
                .body(buildResponse(request, 500, demoService.errorMessage()));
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
                UUID.randomUUID().toString()
        );
    }
}
