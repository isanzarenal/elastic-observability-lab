package com.isanz.observabilitylab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ObservabilitylabApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void okEndpointReturnsSuccessResponse() throws Exception {
        mockMvc.perform(get("/api/demo/ok"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.path").value("/api/demo/ok"))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Request procesada correctamente"))
                .andExpect(jsonPath("$.requestId", notNullValue()))
                .andExpect(jsonPath("$.traceId", notNullValue()));
    }

    @Test
    void errorEndpointReturnsStructuredErrorResponse() throws Exception {
        mockMvc.perform(get("/api/demo/error")
                        .header("X-Request-Id", "test-request-id")
                        .header("X-Trace-Id", "test-trace-id"))
                .andExpect(status().isInternalServerError())
                .andExpect(header().string("X-Request-Id", "test-request-id"))
                .andExpect(header().string("X-Trace-Id", "test-trace-id"))
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.path").value("/api/demo/error"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Error simulado"))
                .andExpect(jsonPath("$.requestId").value("test-request-id"))
                .andExpect(jsonPath("$.traceId").value("test-trace-id"));
    }

    @Test
    void positionEndpointReturnsAggregatedResponseAndPropagatesTraceId() throws Exception {
        mockMvc.perform(get("/api/demo/position").header("X-Trace-Id", "position-trace-id"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Trace-Id", "position-trace-id"))
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.path").value("/api/demo/position"))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.requestId", notNullValue()))
                .andExpect(jsonPath("$.traceId").value("position-trace-id"));
    }

    @Test
    void actuatorHealthEndpointIsAvailable() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
