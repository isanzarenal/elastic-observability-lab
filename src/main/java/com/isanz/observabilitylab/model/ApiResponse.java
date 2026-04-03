package com.isanz.observabilitylab.model;

import java.time.Instant;

public record ApiResponse(
        Instant timestamp,
        String path,
        int status,
        String message,
        String requestId,
        String traceId
) {
}
