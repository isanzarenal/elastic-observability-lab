package com.isanz.observabilitylab.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "observability")
public record ObservabilityProperties(
        String serviceName,
        String environment
) {
}
