package com.isanz.observabilitylab.service;

import java.util.concurrent.ThreadLocalRandom;

import com.isanz.observabilitylab.logging.FlowEventFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DownstreamServiceSimulator {

    private final FlowEventFactory flowEventFactory;
    private final ElasticLogService elasticLogService;

    public ServiceCallResult simulateCall(String serviceName, String traceId, String requestId) {
        long durationMs = ThreadLocalRandom.current().nextLong(80, 401);
        sleep(durationMs);

        int scenario = ThreadLocalRandom.current().nextInt(100);
        if (scenario < 15) {
            ServiceCallResult result = new ServiceCallResult(
                    serviceName,
                    "FAILURE",
                    durationMs,
                    serviceName + " service failed"
            );
            elasticLogService.index(flowEventFactory.createServiceEvent(
                    traceId,
                    requestId,
                    serviceName,
                    "service.call.failed",
                    result.message(),
                    durationMs,
                    result.outcome()
            ));
            return result;
        }

        if (scenario < 35) {
            ServiceCallResult result = new ServiceCallResult(
                    serviceName,
                    "DEGRADED",
                    durationMs,
                    serviceName + " service responded with degraded performance"
            );
            elasticLogService.index(flowEventFactory.createServiceEvent(
                    traceId,
                    requestId,
                    serviceName,
                    "service.call.completed",
                    result.message(),
                    durationMs,
                    result.outcome()
            ));
            return result;
        }

        ServiceCallResult result = new ServiceCallResult(
                serviceName,
                "SUCCESS",
                durationMs,
                serviceName + " service completed successfully"
        );
        elasticLogService.index(flowEventFactory.createServiceEvent(
                traceId,
                requestId,
                serviceName,
                "service.call.completed",
                result.message(),
                durationMs,
                result.outcome()
        ));
        return result;
    }

    private void sleep(long durationMs) {
        try {
            Thread.sleep(durationMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    public record ServiceCallResult(
            String serviceName,
            String outcome,
            long durationMs,
            String message
    ) {
    }
}
