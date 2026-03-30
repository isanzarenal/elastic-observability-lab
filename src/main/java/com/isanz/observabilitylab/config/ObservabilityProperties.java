package com.isanz.observabilitylab.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "observability")
public record ObservabilityProperties(
        boolean enabled,
        String serviceName,
        String environment,
        String elasticsearchUrl,
        String logsIndex
) {
}
