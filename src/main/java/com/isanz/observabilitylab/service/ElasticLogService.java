package com.isanz.observabilitylab.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.isanz.observabilitylab.config.ObservabilityProperties;
import com.isanz.observabilitylab.model.ElasticLogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ElasticLogService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final ObservabilityProperties observabilityProperties;

    public void index(ElasticLogEvent event) {
        index(event, observabilityProperties.logsIndex());
    }

    public void index(Object event, String indexName) {
        if (!observabilityProperties.enabled()) {
            return;
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(buildUri(indexName))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(serialize(event)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                log.warn("Failed to index log event in Elasticsearch. status={} body={}",
                        response.statusCode(), response.body());
            }
        } catch (IOException | InterruptedException ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            String reason = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            log.warn("Failed to send event to Elasticsearch: {}", reason);
            log.debug("Elasticsearch indexing failure details", ex);
        }
    }

    private URI buildUri(String indexName) {
        String baseUrl = observabilityProperties.elasticsearchUrl().replaceAll("/+$", "");
        String index = URLEncoder.encode(indexName, StandardCharsets.UTF_8);
        return URI.create(baseUrl + "/" + index + "/_doc");
    }

    private String serialize(Object event) throws JsonProcessingException {
        return objectMapper.writeValueAsString(event);
    }
}
