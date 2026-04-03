package com.isanz.observabilitylab.service;

import java.util.List;

import com.isanz.observabilitylab.logging.FlowEventFactory;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PositionService {

    private static final List<String> DOWNSTREAM_SERVICES = List.of("cards", "loans", "deposits", "transfers");

    private final DownstreamServiceSimulator downstreamServiceSimulator;
    private final FlowEventFactory flowEventFactory;
    private final ElasticLogService elasticLogService;

    public String generatePosition(HttpServletRequest request, String traceId, String requestId) {
        long startTime = System.currentTimeMillis();
        elasticLogService.index(flowEventFactory.createGatewayEvent(
                request,
                traceId,
                requestId,
                "request.received",
                "Position flow received by gateway",
                0,
                "SUCCESS"
        ));

        List<DownstreamServiceSimulator.ServiceCallResult> results = DOWNSTREAM_SERVICES.stream()
                .map(service -> downstreamServiceSimulator.simulateCall(service, traceId, requestId))
                .toList();

        long totalDuration = System.currentTimeMillis() - startTime;
        String finalOutcome = deriveOutcome(results);
        String summary = buildSummary(results);

        elasticLogService.index(flowEventFactory.createServiceEvent(
                traceId,
                requestId,
                "position",
                "request.completed",
                "Position flow completed: " + summary,
                totalDuration,
                finalOutcome
        ));

        return "Position flow completed: " + summary;
    }

    private String deriveOutcome(List<DownstreamServiceSimulator.ServiceCallResult> results) {
        boolean hasFailure = results.stream().anyMatch(result -> "FAILURE".equals(result.outcome()));
        if (hasFailure) {
            return "FAILURE";
        }

        boolean hasDegraded = results.stream().anyMatch(result -> "DEGRADED".equals(result.outcome()));
        if (hasDegraded) {
            return "DEGRADED";
        }

        return "SUCCESS";
    }

    private String buildSummary(List<DownstreamServiceSimulator.ServiceCallResult> results) {
        long successCount = results.stream().filter(result -> "SUCCESS".equals(result.outcome())).count();
        long degradedCount = results.stream().filter(result -> "DEGRADED".equals(result.outcome())).count();
        long failureCount = results.stream().filter(result -> "FAILURE".equals(result.outcome())).count();
        return "success=" + successCount + ", degraded=" + degradedCount + ", failure=" + failureCount;
    }
}
