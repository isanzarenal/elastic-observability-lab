package com.isanz.observabilitylab.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.isanz.observabilitylab.config.ObservabilityProperties;
import com.isanz.observabilitylab.logging.FlowEventFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthEventService {

    private final ObservabilityProperties observabilityProperties;
    private final FlowEventFactory flowEventFactory;
    private final ElasticLogService elasticLogService;

    @Scheduled(
            initialDelayString = "${observability.health-interval-ms:15000}",
            fixedDelayString = "${observability.health-interval-ms:15000}"
    )
    public void publishHealthEvents() {
        if (!observabilityProperties.enabled() || !observabilityProperties.healthEnabled()) {
            return;
        }

        List<String> services = observabilityProperties.healthServices();
        if (services == null || services.isEmpty()) {
            return;
        }

        for (String serviceName : services) {
            String status = randomStatus();
            String message = "Health check for " + serviceName + ": " + status;
            elasticLogService.index(
                    flowEventFactory.createHealthEvent(serviceName, status, message),
                    observabilityProperties.healthIndex()
            );
        }

        log.debug("Published health events for {} services", services.size());
    }

    private String randomStatus() {
        int value = ThreadLocalRandom.current().nextInt(100);
        if (value < 10) {
            return "DOWN";
        }
        if (value < 30) {
            return "DEGRADED";
        }
        return "UP";
    }
}
