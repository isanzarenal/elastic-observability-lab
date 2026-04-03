package com.isanz.observabilitylab.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "observability")
public record ObservabilityProperties(
        boolean enabled,
        String serviceName,
        String environment,
        String elasticsearchUrl,
        String logsIndex,
        String traceHeaderName,
        String healthIndex,
        boolean healthEnabled,
        long healthIntervalMs,
        List<String> healthServices
) {
}
